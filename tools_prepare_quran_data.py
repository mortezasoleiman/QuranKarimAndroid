#!/usr/bin/env python3
import json, pathlib, urllib.request, urllib.parse, hashlib, sys
ROOT=pathlib.Path(__file__).resolve().parent
ASSETS=ROOT/"app/src/main/assets/quran"
TRANSLATIONS={"fooladvand":"fa.fooladvand","makarem":"fa.makarem","ghomshei":"fa.ghomshei","ansarian":"fa.ansarian"}
def fetch(url,data=None):
 req=urllib.request.Request(url,data=data,headers={"User-Agent":"QuranKarimAndroid/1.0"})
 with urllib.request.urlopen(req,timeout=90) as r:return r.read().decode("utf-8-sig")
def parse(raw,label):
 out={}
 for i,line in enumerate(raw.splitlines(),1):
  if not line.strip() or line.lstrip().startswith("#"):continue
  p=line.split("|",2)
  if len(p)!=3:raise ValueError(f"{label}: bad row {i}")
  k=(int(p[0]),int(p[1]))
  if k in out:raise ValueError(f"{label}: duplicate {k}")
  out[k]=p[2]
 return out
def main():
 surahs=json.loads((ASSETS/"surahs.json").read_text(encoding="utf-8"))
 if len(surahs)!=114:raise ValueError("Expected 114 surahs")
 form=urllib.parse.urlencode({"quranType":"uthmani","outType":"txt-2","marks":"true","sajdah":"true","tatweel":"true","agree":"true"}).encode()
 raw_ar=fetch("https://tanzil.net/pub/download/index.php",form); arabic=parse(raw_ar,"Arabic")
 if len(arabic)!=6236 or {s for s,a in arabic}!=set(range(1,115)):raise ValueError(f"Arabic dataset must contain 6236 verses across 114 surahs, got {len(arabic)}")
 actual={}
 for s in range(1,115):
  nums=sorted(a for ss,a in arabic if ss==s)
  if nums!=list(range(1,len(nums)+1)):raise ValueError(f"Arabic verse numbering gap in surah {s}")
  actual[s]=len(nums)
 # Trust the downloaded Tanzil verse numbering as the source of truth for per-surah counts.
 for s in surahs:s["ayah_count"]=actual[s["number"]]
 alltr={}; hashes={"arabic_sha256":hashlib.sha256(raw_ar.encode()).hexdigest()}
 for key,code in TRANSLATIONS.items():
  raw=fetch("https://tanzil.net/trans/"+code); data=parse(raw,code)
  if set(data)!=set(arabic) or any(not v.strip() for v in data.values()):raise ValueError(f"{code}: verse coverage mismatch")
  alltr[key]=data;hashes[code+"_sha256"]=hashlib.sha256(raw.encode()).hexdigest()
 def save(folder,n,data,count):
  folder.mkdir(parents=True,exist_ok=True)
  vals=[data[(n,a)] for a in range(1,count+1)]
  (folder/f"{n}.json").write_text(json.dumps(vals,ensure_ascii=False,separators=(",",":")),encoding="utf-8")
 for s in surahs:
  n=s["number"];count=s["ayah_count"]
  save(ASSETS/"arabic",n,arabic,count)
  for key,data in alltr.items():save(ASSETS/"translations"/key,n,data,count)
 (ASSETS/"surahs.json").write_text(json.dumps(surahs,ensure_ascii=False,indent=2),encoding="utf-8")
 (ASSETS/"data_manifest.json").write_text(json.dumps({"surahs":114,"ayahs":6236,"translations":list(TRANSLATIONS.values()),"sha256":hashes},ensure_ascii=False,indent=2),encoding="utf-8")
 print("SUCCESS: verified 114 surahs, 6236 ayahs, Arabic + four translations")
if __name__=="__main__":
 try:main()
 except Exception as e:print("ERROR:",e,file=sys.stderr);raise
