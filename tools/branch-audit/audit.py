#!/usr/bin/env python3
"""Read-only comparison of main, remote branches, and preserved snapshots."""
import collections, json, re, subprocess
from pathlib import Path

BASE = "origin/main"
SETTINGS = re.compile(r"(settings?|preferences?|config|reader|extension|security|backup|download|library|theme|navigation)", re.I)
UI = re.compile(r"(^|/)(ui|presentation|screens?|widgets?)(/|$)|navigation|layout|theme", re.I)
TEXT = {".kt",".kts",".java",".xml",".json",".toml",".yaml",".yml",".properties",".md"}

def git(*args):
    return subprocess.check_output(["git", *args], text=True, errors="replace").strip()

def tree(ref):
    out = {}
    for line in git("ls-tree","-r","--full-tree",ref).splitlines():
        meta,path=line.split("\t",1); fields=meta.split()
        if len(fields)==3 and fields[1]=="blob": out[path]=fields[2]
    return out

def read_blob(ref,path):
    return subprocess.check_output(["git","show",f"{ref}:{path}"])

def is_setting(path):
    return bool(SETTINGS.search(path)) and Path(path).suffix.lower() in TEXT

def is_ui(path):
    return bool(UI.search(path))

main_all=tree(BASE)
main={p:s for p,s in main_all.items() if not p.startswith(".branch-imports/")}
roots=sorted({p.split("/",2)[1] for p in main_all if p.startswith(".branch-imports/") and len(p.split("/",2))==3})
snapshots={}
for root in roots:
    prefix=f".branch-imports/{root}/"
    snapshots[root]={p[len(prefix):]:s for p,s in main_all.items() if p.startswith(prefix) and p[len(prefix):]}

report={"base_ref":BASE,"main_commit":git("rev-parse",BASE),"main_files":len(main),"snapshot_roots":roots,
        "snapshots":{},"remote_branches":[],"exact_duplicate_content_groups":[],
        "same_path_containment_candidates":[],"safety":{"source_files_modified":False,"files_deleted":False,"automatic_merge_performed":False,"ui_changes_performed":False}}

refs=git("for-each-ref","--format=%(refname:short)","refs/remotes/origin").splitlines()
for ref in sorted(x for x in refs if x not in {"origin/HEAD","origin/audit/branch-settings-scan"}):
    try:
        counts=git("rev-list","--left-right","--count",f"{BASE}...{ref}").split()
        paths=git("diff","--name-status",f"{BASE}...{ref}").splitlines()
        report["remote_branches"].append({"ref":ref,"main_only_commits":int(counts[0]),"branch_only_commits":int(counts[1]),"changed_path_count":len(paths),"changed_paths_sample":paths[:100]})
    except subprocess.CalledProcessError as e:
        report["remote_branches"].append({"ref":ref,"error":str(e)})

for root,files in snapshots.items():
    common=set(main)&set(files)
    changed=sorted(p for p in common if main[p]!=files[p])
    only_snap=sorted(set(files)-set(main))
    setting_changed=[p for p in changed if is_setting(p)]
    setting_new=[p for p in only_snap if is_setting(p)]
    ui_paths=sorted(p for p in changed+only_snap if is_ui(p))
    report["snapshots"][root]={"file_count":len(files),
        "same_path_same_content":sum(main[p]==files[p] for p in common),
        "same_path_different_content":len(changed),"only_in_snapshot":len(only_snap),
        "only_in_main":len(set(main)-set(files)),"settings_changed":setting_changed[:500],
        "settings_only_in_snapshot":setting_new[:500],"ui_paths_review_only":ui_paths[:500],
        "changed_paths_sample":changed[:200],"snapshot_only_paths_sample":only_snap[:200]}
    for path in changed:
        if not is_setting(path): continue
        try: a=read_blob(BASE,path); b=read_blob(BASE,f".branch-imports/{root}/{path}")
        except Exception: continue
        if len(a)<100 or len(b)<100 or max(len(a),len(b))>1_000_000: continue
        na=re.sub(rb"\s+",b" ",a).strip(); nb=re.sub(rb"\s+",b" ",b).strip()
        if na in nb and len(na)<len(nb):
            report["same_path_containment_candidates"].append({"snapshot":root,"path":path,"contained":"main","contains":root,"review_only":True})
        elif nb in na and len(nb)<len(na):
            report["same_path_containment_candidates"].append({"snapshot":root,"path":path,"contained":root,"contains":"main","review_only":True})

locations=collections.defaultdict(list)
for p,s in main.items(): locations[s].append("main:"+p)
for root,files in snapshots.items():
    for p,s in files.items(): locations[s].append(root+":"+p)
dups=[{"blob_sha":s,"count":len(v),"locations":v[:30]} for s,v in locations.items() if len(v)>1]
report["exact_duplicate_content_groups"]=sorted(dups,key=lambda x:(-x["count"],x["blob_sha"]))[:500]

lines=["# AKARI read-only branch and settings audit","",
 f"Main commit: {report['main_commit']}",f"Main files excluding snapshots: {len(main)}",
 f"Preserved snapshots: {len(snapshots)}",f"Remote branches inspected: {len(report['remote_branches'])}","",
 "## Safety","",
 "This workflow reads repository objects and writes reports only in the runner workspace.",
 "It does not edit source files, delete files, merge branches, or change UI.",
 "Duplicate/containment findings are review candidates only; they are not deletion instructions.","",
 "## Snapshot comparisons",""]
for root,d in report["snapshots"].items():
    lines += [f"### {root}",f"Files: {d['file_count']}",f"Same path/same content: {d['same_path_same_content']}",
      f"Same path/different content: {d['same_path_different_content']}",f"Only in snapshot: {d['only_in_snapshot']}",
      f"Only in Main: {d['only_in_main']}",f"Changed settings paths: {len(d['settings_changed'])}",
      f"Settings only in snapshot: {len(d['settings_only_in_snapshot'])}",
      f"UI-related paths for review: {len(d['ui_paths_review_only'])}",""]
    for title,key in [("Changed settings","settings_changed"),("Settings only in snapshot","settings_only_in_snapshot"),("UI-related paths","ui_paths_review_only")]:
        lines.append(title+":")
        vals=d[key]
        lines.extend("- "+p for p in vals[:100] if vals) if vals else lines.append("- None detected")
        lines.append("")
lines += ["## Exact duplicate content groups",f"Groups found: {len(dups)}"]
for x in dups[:100]: lines.append(f"- {x['blob_sha'][:12]} x {x['count']}: "+"; ".join(x["locations"][:8]))
lines += ["","## Same-path containment candidates",f"Candidates: {len(report['same_path_containment_candidates'])}"]
for x in report["same_path_containment_candidates"][:100]:
    lines.append(f"- {x['snapshot']} / {x['path']}: {x['contained']} content is contained in {x['contains']} (manual review only)")
lines += ["","## Remote branches"]
for x in report["remote_branches"]:
    if "error" in x: lines.append(f"- {x['ref']}: {x['error']}")
    else: lines.append(f"- {x['ref']}: branch-only commits {x['branch_only_commits']}; main-only commits {x['main_only_commits']}; changed paths {x['changed_path_count']}")
lines += ["","## Merge guardrail","Only settings additions may be proposed for a later reviewed change. Preserve all existing Main behavior and UI/navigation files. This report performs no merge or deletion."]
Path("branch-audit-report.md").write_text("\n".join(lines)+"\n",encoding="utf-8")
Path("branch-audit-report.json").write_text(json.dumps(report,indent=2),encoding="utf-8")
print(f"Audit complete: {len(snapshots)} snapshots, {len(report['remote_branches'])} remote branches, {len(dups)} duplicate groups.")
