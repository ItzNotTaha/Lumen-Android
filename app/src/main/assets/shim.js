(()=>{const A=window.Android,on={},tabs={},wait={},dec=new TextDecoder();let n=0,auto=false,fails=0,handler;
const emit=(c,v)=>(on[c]||[]).forEach(f=>f(v));
const fetch_=u=>new Promise((ok,no)=>{const id=++n;wait[id]=[ok,no];A.fetch(id,String(u))});
window.__f=(id,status,url,b64)=>{const [ok,no]=wait[id];delete wait[id];if(!status)return no(Error('net'));ok({ok:status<400,status,url,text:async()=>dec.decode(Uint8Array.from(atob(b64),c=>c.charCodeAt(0)))})};
const ses={protocol:{handle:(s,h)=>handler=h}},ipc={};let data;
const mods={electron:{app:{getPath:()=>''},net:{fetch:fetch_},protocol:{registerSchemesAsPrivileged(){}},session:{defaultSession:ses,fromPartition:()=>({protocol:{handle(){}}})}},
 fs:{readFileSync:()=>A.read(),promises:{writeFile:async(f,s)=>{data=s},rename:async()=>A.write(data)}},path:{join:()=>'index'}};
const exports={};new Function('require','exports','setImmediate',A.asset('search.js'))(m=>mods[m],exports,f=>setTimeout(f));
exports.start({on:(c,f)=>ipc[c]=f});
async function render(id,url){const r=(await handler({url})).body.getReader();let first=true;for(;;){const {done,value}=await r.read();if(done)break;if(tabs[id]?.url!==url)return;A.render(id,url,dec.decode(value),first);first=false}}
async function probe(){if(!auto)return;let ok=false;try{ok=(await fetch_('https://www.google.com/generate_204')).status===204}catch{}if(!auto)return;fails=ok?0:fails+1;if(ok)emit('net','direct');else if(fails>=2)emit('net','local');else setTimeout(probe,1000)}
setInterval(probe,20000);
window.api={on:(c,f)=>(on[c]||=[]).push(f),prefs:v=>{A.block(!!v.block);if(v.auto!==auto){auto=v.auto;fails=0;if(auto)setTimeout(probe);else setTimeout(()=>emit('net','direct'))}},
 clear:()=>A.clear(),suggest:async q=>exports.suggest(q),warm(){},dl(){},netcheck:async()=>'local',sites:(l,now)=>ipc.sites(null,l,now),chrome:navigator.userAgent.match(/Chrome\/([\d.]+)/)?.[1]||''};
const make=document.createElement.bind(document);
document.createElement=(t,o)=>{if(t!=='webview')return make(t,o);const v=make('div'),id=++n,s=tabs[id]={v,url:'',back:false,fwd:false};
 const load=async u=>{s.url=u;if(u.startsWith('lumen:')){A.open(id,'');v.fire('did-navigate');render(id,u)}else A.open(id,u)};
 v.fire=(name,d)=>v.dispatchEvent(Object.assign(new Event(name),d));
 Object.defineProperty(v,'src',{set:load});
 Object.assign(v,{loadURL:async u=>load(u),getURL:()=>s.url,canGoBack:()=>s.back,canGoForward:()=>s.fwd,goBack:()=>A.act(id,'back'),goForward:()=>A.act(id,'fwd'),reload:()=>s.url.startsWith('lumen:')?load(s.url):A.act(id,'reload'),
  setZoomFactor(z){A.zoom(id,Math.round(z*100))},setZoomLevel(){},getZoomLevel:()=>0,setAudioMuted(){},isAudioMuted:()=>false,isCurrentlyAudible:()=>false,findInPage:q=>A.find(id,q),stopFindInPage:()=>A.find(id,''),
  remove(){A.close(id);delete tabs[id];HTMLElement.prototype.remove.call(v)}});return v};
window.__ev=(id,name,d)=>{const s=tabs[id];if(!s)return;if(d.url){if(d.url.startsWith('lumen:'))return s.v.loadURL(d.url);s.url=d.url}if('back'in d){s.back=d.back;s.fwd=d.fwd}s.v.fire(name,d)};
window.__back=()=>{const open=['#sheet','#set','#panel','#dlp'].map(x=>document.querySelector(x)).find(e=>e&&!e.classList.contains('hide'));if(open)return open.classList.add('hide');const t=Object.values(tabs).find(x=>!x.v.classList.contains('hide'));if(!t)return A.exit();t.back?A.act(+Object.keys(tabs).find(k=>tabs[k]===t),'back'):emit('cmd','home')};
setInterval(()=>{const covered=['#sheet','#set','#panel','#dlp','#sg'].some(x=>{const e=document.querySelector(x);return e&&!e.classList.contains('hide')}),st=document.querySelector('#stage').getBoundingClientRect();
 for(const [id,s] of Object.entries(tabs))A.layout(+id,!covered&&s.v.isConnected&&!s.v.classList.contains('hide'),Math.round(st.top)+(document.querySelector('#fb.hide')?0:56),Math.max(0,Math.round(innerHeight-st.bottom)))},200);
addEventListener('DOMContentLoaded',()=>{const c=make('style');c.textContent='#tabs{overflow-x:auto}#bar,header{overflow-x:auto}#set{overflow:auto}#side{min-width:90px}input{min-width:0!important;max-width:55vw}';document.head.append(c)})})();
