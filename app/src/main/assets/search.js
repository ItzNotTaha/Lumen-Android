window.__search=(require,exports,setImmediate)=>{
// Lumen Local Search Engine: indexes user-selected sites on this device.
const {app,net,protocol,session}=require('electron');
const fs=require('fs'),path=require('path');
const TOTAL=20000;
const norm=s=>String(s||'').normalize('NFKC').replace(/[يى]/g,'ی').replace(/ك/g,'ک').replace(/[أإآ]/g,'ا').replace(/[\u064B-\u065F\u0640\u200C-\u200F]/g,'').replace(/[۰-۹٠-٩]/g,d=>String(d.charCodeAt(0)&15)).toLowerCase();
const dec=s=>String(s||'').replace(/&#(x?)([0-9a-f]+);/gi,(m,x,n)=>{try{return String.fromCodePoint(parseInt(n,x?16:10))}catch{return' '}}).replace(/&nbsp;|&zwnj;/g,' ').replace(/&lt;/g,'<').replace(/&gt;/g,'>').replace(/&quot;/g,'"').replace(/&#39;|&apos;/g,"'").replace(/&amp;/g,'&');
const esc=s=>String(s).replace(/[&<>"']/g,c=>({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]));
let pages=null,sites=[],busy=false,note='';
const file=()=>path.join(app.getPath('userData'),'search-index.json');
const load=()=>{if(!pages)try{const x=JSON.parse(fs.readFileSync(file(),'utf8'));pages=Array.isArray(x)?x.filter(p=>p&&typeof p.url==='string'&&/^https?:\/\//i.test(p.url)):[]}catch{pages=[]}return pages};
const NEWS=`farsnews.ir isna.ir irna.ir tasnimnews.com mehrnews.com yjc.ir ilna.ir iribnews.ir khabaronline.ir tabnak.ir entekhab.ir asriran.com mashreghnews.ir hamshahrionline.ir donya-e-eqtesad.com eghtesadnews.com tejaratnews.com ecoiran.com boursenews.ir sena.ir shana.ir ana.ir snn.ir borna.news iqna.ir ibna.ir imna.ir chtn.ir mizanonline.ir icana.ir dolat.ir leader.ir president.ir jamejamonline.ir kayhan.ir etemadnewspaper.ir sharghdaily.com vatanemrooz.ir javanonline.ir khorasannews.com rajanews.com jahannews.com alef.ir fararu.com rouydad24.ir faradeed.ir bartarinha.ir namnak.com beytoote.com setare.com salamatnews.com hidoctor.ir varzesh3.com khabarvarzeshi.com footballi.net tarafdari.com zoomit.ir digiato.com itmen.ir itiran.com peivast.com citna.ir ictnews.ir zoomg.ir gamefa.com zoomji.ir filimo.com caffecinema.com banifilm.ir musicema.com virgool.io ninisite.com chetor.com faradars.org maktabkhooneh.org blog.faradars.org kojaro.com alibaba.ir pedal.ir asbe-bokhar.com digikala.com torob.com divar.ir sheypoor.com tgju.org bonbast.com time.ir sanjesh.org medu.ir msrt.ir behdasht.gov.ir irimo.ir rahvar120.ir arzdigital.com ramzarz.news nabzebourse.com bourse24.ir ettelaat.com iran-newspaper.com aftabnews.ir shabestan.ir defapress.ir sobhe.ir parsine.com rokna.net ghatreh.com akharinkhabar.ir niniban.com ensafnews.com didarnews.ir tinn.ir tnews.ir`.split(/\s+/);
const host=s=>String(s||'').replace(/^www\./i,'').toLowerCase();
async function get(u,ms=3500){const r=await net.fetch(u,{signal:AbortSignal.timeout(ms),credentials:'omit'});if(!r.ok)throw Error(r.status);return{url:r.url||u,body:(await r.text()).slice(0,900000)}}
const web=(u,base)=>{try{const x=new URL(dec(u).trim(),base);return/^https?:$/.test(x.protocol)?x.href:''}catch{return''}};
const clean=x=>dec(dec(String(x||'').replace(/<!\[CDATA\[|\]\]>/g,'')).replace(/<[^>]+>/g,' ')).replace(/\s+/g,' ').trim();
function feed(body,base){const out=[];for(const [x] of body.matchAll(/<(item|entry)\b[\s\S]*?<\/\1>/gi)){
 const tag=n=>x.match(new RegExp('<'+n+'\\b[^>]*>([\\s\\S]*?)</'+n+'>','i'))?.[1]||'';
 const url=web(clean(tag('link'))||x.match(/<link[^>]+href=["']([^"']+)/i)?.[1]||'',base),title=clean(tag('title'));
 const img=x.match(/<(?:enclosure|media:content|media:thumbnail)[^>]+url=["']([^"']+)/i)?.[1]||dec(x).match(/<img[^>]+src=["']([^"']+)/i)?.[1];
 if(url&&title)out.push({url,title:title.slice(0,240),description:clean(tag('description')||tag('summary')).slice(0,400),img:img?web(img,base):'',updated:Date.now()})}return out}
async function site(d){const root=/^https?:/.test(d)?d:'https://'+d;
 for(const p of ['/rss','/feed'])try{const {url,body}=await get(new URL(p,root).href),got=feed(body,url);if(got.length)return got.slice(0,60)}catch(e){if(e.name==='TimeoutError')return[]}
 const {url,body}=await get(root),out=new Map();
 for(const m of body.matchAll(/<a\s[^>]*?href=["']([^"'#]+)["'][^>]*>([\s\S]*?)<\/a>/gi)){const link=web(m[1],url),title=clean(m[2]),img=m[2].match(/<img[^>]+?(?:data-src|data-lazy-src|data-original|src)=["']([^"']+)/i)?.[1];
  if(link&&title.length>20&&title.length<200)out.set(link,{url:link,title,description:'',img:img?web(img,url):'',updated:Date.now()})}
 return [...out.values()].slice(0,60)}
async function crawl(){if(busy)return;busy=true;load();
 const queue=[...new Set([...sites,...NEWS])];
 let saving=Promise.resolve();const save=()=>saving=saving.then(async()=>{await fs.promises.writeFile(file()+'.tmp',JSON.stringify(pages));await fs.promises.rename(file()+'.tmp',file())}).catch(()=>{});
 let n=0;const worker=async()=>{let d;while((d=queue.shift()))try{const got=await site(d);if(got.length){const u=new Set(got.map(p=>p.url));pages=[...got,...pages.filter(p=>!u.has(p.url))].slice(0,TOTAL);if(++n===5||n%25===0){await save();warm()}}}catch{}};
 try{note='فهرست در حال به‌روزرسانی است';await Promise.all(Array.from({length:8},worker));if(n)await save();warm()}finally{busy=false;note=''}
}
function terms(q){return [...new Set(norm(q).split(/[^\p{L}\p{N}]+/u).filter(w=>w.length>1))].slice(0,12)}
const cache=new WeakMap(),keys=p=>{let k=cache.get(p);if(!k)cache.set(p,k=[norm(p.title),norm((p.description||'')+' '+(p.text||'').slice(0,1500)),p.url.toLowerCase()]);return k};
function warm(){const d=load();let i=0;const step=()=>{for(const end=Math.min(i+300,d.length);i<end;i++)keys(d[i]);if(i<d.length)setImmediate(step)};step()}
function ranked(q,limit=30){const ws=terms(q);if(!ws.length)return[];const out=[];for(const p of load()){const [t,d,u]=keys(p);let score=0;if(ws.every(w=>{const a=t.includes(w),b=d.includes(w),c=u.includes(w);score+=a*8+b*3+c;return a||b||c}))out.push({p,score:score+(t.includes(norm(q))?20:0)})}return out.sort((a,b)=>b.score-a.score||(b.p.updated||0)-(a.p.updated||0)).slice(0,limit)}
function search(q){return ranked(q,60)}
function suggest(q){const ws=terms(q);if(!ws.length)return[];const seen=new Set(),out=[];for(const {p} of ranked(q,80)){for(const s of [p.title,p.description]){const x=String(s||'').trim();const k=norm(x);if(x.length>2&&!seen.has(k)&&ws.every(w=>k.includes(w))){seen.add(k);out.push(x);if(out.length>=7)return out}}}return out}
async function preview(u){try{const {url,body}=await get(u,2000);const m=body.match(/<meta[^>]+(?:property|name)=["'](?:og:image|twitter:image)["'][^>]*content=["']([^"']+)/i)||body.match(/<meta[^>]+content=["']([^"']+)["'][^>]*(?:property|name)=["']og:image["']/i);return m?web(m[1],url):''}catch{return''}}
const seen=new Map();async function videos(q){if(seen.has(q))return seen.get(q);try{const j=JSON.parse((await get('https://www.aparat.com/etc/api/videoBySearch/text/'+encodeURIComponent(q)+'/perpage/20')).body);const out=(j.videobysearch||[]).filter(v=>v.uid).map(v=>({url:'https://www.aparat.com/v/'+encodeURIComponent(v.uid),title:v.title,img:web(v.small_poster||''),by:v.sender_name||''}));if(seen.size>100)seen.clear();seen.set(q,out);return out}catch{return null}}
const pic=u=>/^https?:/.test(u||'')?`<img src="${esc(u)}" loading="lazy" referrerpolicy="no-referrer" alt="">`:'';
const CSS=':root{color-scheme:light dark;--bg:#fff;--tx:#111418;--l:#1a0dab;--m:#41464d;--b:#c4c7cc}@media(prefers-color-scheme:dark){:root{--bg:#17181c;--tx:#f1f3f4;--l:#9cc0ff;--m:#c4c9d0;--b:#50545a}}body{background:var(--bg);color:var(--tx);font:15px/1.9 Arial,Tahoma;margin:0;padding:20px 5%}main{max-width:760px}form input{width:100%;max-width:640px;box-sizing:border-box;font:16px Arial,Tahoma;padding:12px 22px;border:1px solid var(--b);border-radius:30px;background:transparent;color:inherit}nav{display:flex;gap:24px;border-bottom:1px solid var(--b);margin:12px 0}nav a{color:var(--m);text-decoration:none;padding:6px 2px}nav a.on{color:var(--l);border-bottom:3px solid}article{display:flex;gap:16px;margin:24px 0}article div{flex:1;min-width:0}a{color:var(--l);text-decoration:none}h3{font-size:18px;margin:0;font-weight:700}.ph{flex:none!important;width:104px;height:78px;border-radius:10px;background:var(--b) center/cover}small{color:var(--m);display:block}p{margin:2px 0}article img{flex:none;width:104px;height:84px;object-fit:cover;border-radius:10px}.g{display:grid;grid-template-columns:repeat(auto-fill,minmax(210px,1fr));gap:16px}.g img{width:100%;aspect-ratio:16/9;object-fit:cover;border-radius:12px}';
const card=x=>`<a href="${esc(x.url)}">${pic(x.img)}<p>${esc(x.title)}</p><small>${esc(x.by||host(new URL(x.url).hostname))}</small></a>`;
async function* html(q,t){const r=search(q).map(x=>x.p);
 const item=(p,i)=>`<article><div><small>${esc(host(new URL(p.url).hostname))}</small><h3><a href="${esc(p.url)}">${esc(p.title)}</a></h3><p>${esc((p.description||p.text||'').slice(0,200))}</p></div>${p.img?pic(p.img):`<div class="ph" id="i${i}"></div>`}</article>`;
 const more=`<p><a href="https://www.aparat.com/search/${encodeURIComponent(q)}">جستجو در خود آپارات</a></p>`;
 const body=t==='video'?'':t==='img'?`<div class="g">${r.filter(p=>p.img).map(card).join('')||'<p>عکسی پیدا نشد.</p>'}</div>`:r.map(item).join('')||'<p>نتیجه‌ای در فهرست پیدا نشد.</p>';
 const tab=(k,n)=>`<a class="${t===k?'on':''}" href="lumen://search/?q=${encodeURIComponent(q)}&t=${k}">${n}</a>`;
 const vid=t==='img'?null:videos(q);
 yield`<!doctype html><html lang="fa" dir="rtl"><meta charset="utf-8"><title>${esc(q)} - لومن</title><style>${CSS}</style><main><form action="lumen://search/"><input name="q" value="${esc(q)}"></form><nav>${tab('','همه')}${tab('img','تصاویر')}${tab('video','ویدیو')}</nav><small>${r.length} نتیجه از ${load().length} صفحه‌ی ذخیره‌شده. ${esc(note)}</small>${body}`+' '.repeat(1024);
 if(t===''){const got=await Promise.all(r.slice(0,8).map(async(p,i)=>{if(p.img)return'';const u=await preview(p.url);if(!u)return'';p.img=u;return`#i${i}{background-image:url("${u.replace(/\\/g,'%5C').replace(/</g,'%3C')}")}`}));if(got.join(''))yield`<style>${got.join('')}</style>`}
 if(t!=='img'){const v=await vid;yield v?.length?`<h3>ویدیوها</h3><div class="g">${(t==='video'?v:v.slice(0,8)).map(card).join('')}</div>`+(t==='video'?more:''):t==='video'?'<p>ویدیویی دریافت نشد.</p>'+more:''}}
protocol.registerSchemesAsPrivileged([{scheme:'lumen',privileges:{standard:true,secure:true}}]);
exports.start=ipcMain=>{for(const s of [session.defaultSession,session.fromPartition('private')])s.protocol.handle('lumen',async r=>{const u=new URL(r.url);const g=html(u.searchParams.get('q')||'',u.searchParams.get('t')||''),enc=new TextEncoder();return new Response(new ReadableStream({async pull(c){const x=await g.next();x.done?c.close():c.enqueue(enc.encode(x.value))}}),{headers:{'content-type':'text/html;charset=utf-8'}})});
 ipcMain.on('sites',(e,list,now)=>{sites=String(list).split(/[\s,،]+/).filter(Boolean).slice(0,200);if(now)crawl()});setTimeout(warm,1500);setTimeout(crawl,load().length?30000:1000);setInterval(crawl,30*60e3)};
exports.suggest=suggest;

};
