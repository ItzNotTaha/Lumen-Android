(()=>{const c=el('style',{textContent:`
#top,#bar [data-c]:not(#star),#marks{display:none!important}
#bar{margin:8px 10px 0;border-radius:30px;padding:4px 8px}#bar input{max-width:none!important;flex:1}
#stage{margin:6px 0 0;border-radius:22px 22px 0 0}
#home{overflow:auto}#home:not(.photo){background:linear-gradient(130deg,#0b1026,#3b1c78,#0a5c73,#161040);background-size:320% 320%;animation:au 16s ease infinite;color:#fff}
@keyframes au{50%{background-position:100% 100%}}
#logo{font-size:64px!important;background:linear-gradient(90deg,#7cf7ff,#b98cff,#ff8ad8,#7cf7ff);background-size:300%;-webkit-background-clip:text;color:transparent!important;animation:au 6s linear infinite}
#dock{display:flex;justify-content:space-around;padding:8px 4px 10px}
#dock button,.g button{display:flex;flex-direction:column;align-items:center;gap:4px;font-size:11px;transition:transform .15s}
#dock button:active,.g button:active{transform:scale(.85)}
svg.i{width:23px;height:23px;fill:none;stroke:currentColor;stroke-width:1.8;stroke-linecap:round;stroke-linejoin:round}
#sheet{position:fixed;inset:0;z-index:20;background:#0009;display:flex;align-items:flex-end}
#sheet>div{width:100%;max-height:75%;overflow:auto;background:var(--bg);border-radius:28px 28px 0 0;padding:20px 14px;animation:up .3s cubic-bezier(.2,.9,.3,1)}
@keyframes up{from{transform:translateY(100%)}}
.g{display:grid;grid-template-columns:repeat(4,1fr);gap:18px 6px}
.g i{display:grid;place-items:center;width:52px;height:52px;border-radius:18px;color:#fff;background:linear-gradient(135deg,#6a5cff,#00c2d1)}
.t{display:flex;gap:8px;padding:14px;margin-bottom:8px;border-radius:18px;background:#8882}.t span{flex:1;overflow:hidden;white-space:nowrap;text-overflow:ellipsis}
#set{flex-direction:column}#side{width:auto!important;display:grid!important;grid-template-columns:1fr 1fr;gap:8px!important}
#side button{text-align:center!important;padding:14px!important;border-radius:18px!important;background:#8882}
#side button.on{background:linear-gradient(135deg,#6a5cff,#00c2d1);color:#fff}#body{overflow:visible!important;padding:12px!important}`});document.head.append(c);
const P={back:'M9 5l7 7-7 7',fwd:'M15 5l-7 7 7 7',home:'M4 11l8-7 8 7v9H4z',tabs:'M5 8h11v11H5zM9 5h10v10',menu:'M4 7h16M4 12h16M4 17h16',plus:'M12 5v14M5 12h14',share:'M12 15V4M8 8l4-4 4 4M5 13v7h14v-7',pdf:'M6 3h9l4 4v14H6zM9 13h7M9 17h7',moon:'M20 14A8 8 0 1110 4a7 7 0 0010 10z',lang:'M12 3a9 9 0 100 18 9 9 0 000-18M3 12h18M12 3c4 4 4 14 0 18-4-4-4-14 0-18',read:'M3 5h7l2 2 2-2h7v14h-7l-2 2-2-2H3zM12 7v14',scroll:'M7 6l5 5 5-5M7 13l5 5 5-5',img:'M4 5h16v14H4zM4 17l5-5 4 4 3-3 4 4',find:'M11 4a7 7 0 100 14 7 7 0 000-14M16 16l5 5',star:'M12 3l3 6 6 1-4.5 4 1 6-5.500-3-5.500 3 1-6L3 10l6-1z',time:'M12 3a9 9 0 100 18 9 9 0 000-18M12 7v5l4 2',down:'M12 4v11M8 11l4 4 4-4M5 20h14',set:'M4 8h10M18 8h2M4 16h2M10 16h10M16 5v6M8 13v6'};
const ic=n=>'<svg class="i" viewBox="0 0 24 24"><path d="'+P[n]+'"/></svg>';
const sheet=el('div',{id:'sheet',className:'hide'}),box=el('div');sheet.append(box);document.body.append(sheet);
const shut=()=>sheet.classList.add('hide');sheet.onclick=e=>{if(e.target===sheet)shut()};
const btn=([n,label,f])=>{const b=el('button',{innerHTML:'<i>'+ic(n)+'</i>'+label});b.onclick=()=>{shut();f()};return b};
const run=code=>{if(cur&&cur.view&&/^http/.test(cur.url))Android.tool('js',code)};
let noimg=false,desk=false;
window.__voice=t=>{const u=$('#url');u.value=t;u.dispatchEvent(new KeyboardEvent('keydown',{key:'Enter',bubbles:true}));if(u.form)u.form.requestSubmit()};
function menu(){box.innerHTML='';const g=el('div',{className:'g'});g.append(...[
['share','اشتراک',()=>cur.url&&Android.tool('share',cur.url)],
['pdf','ذخیره PDF',()=>Android.tool('pdf','')],
['moon','شب‌کردن سایت',()=>run("var s=document.documentElement.style;s.filter=s.filter?'':'invert(.92) hue-rotate(180deg)'")],
['lang','ترجمه فارسی',()=>/^http/.test(cur.url)&&newTab('https://translate.google.com/translate?sl=auto&tl=fa&u='+encodeURIComponent(cur.url))],
['read','حالت مطالعه',()=>run("var a=document.querySelector('article,main')||document.body,t=a.innerText;document.body.innerText=t;document.body.style.cssText='font-size:20px;line-height:2;padding:20px;background:#f7f0df;color:#222;white-space:pre-wrap'")],
['scroll','اسکرول خودکار',()=>run("window.__s?(clearInterval(__s),__s=0):__s=setInterval(()=>scrollBy(0,1),25)")],
['img',noimg?'عکس‌ها روشن':'صرفه‌جویی حجم',()=>{noimg=!noimg;Android.tool('img',noimg?'0':'1')}],
['find','جستجوی صوتی',()=>Android.tool('voice','')],
['share','کپی لینک',()=>cur.url&&Android.tool('copy',cur.url)],
['home',desk?'نسخه موبایل':'نسخه کامل سایت',()=>{if(cur.view){desk=!desk;Android.tool('desk',desk?'1':'0')}}],
['tabs','تب بسته‌شده',()=>cmd('reopen')],
['find','جستجو در صفحه',()=>cmd('find')],['star','نشانک',()=>cmd('star')],['time','تاریخچه',()=>cmd('history')],['down','دانلودها',()=>cmd('downloads')],['set','تنظیمات',()=>cmd('settings')]].map(btn));box.append(g);sheet.classList.remove('hide')}
function overview(){box.innerHTML='';for(const t of tabs){const r=el('div',{className:'t'}),s=el('span',{textContent:t.title||'تب جدید'}),x=el('button',{textContent:'×'});s.onclick=()=>{shut();activate(t)};x.onclick=()=>{closeTab(t);setTimeout(overview,250)};r.append(s,x);box.append(r)}
const n=el('div',{className:'g'});n.append(btn(['plus','تب جدید',()=>newTab()]));box.append(n);sheet.classList.remove('hide')}
const dock=el('div',{id:'dock'});for(const [n,l,f] of [['back','عقب',()=>cmd('back')],['fwd','جلو',()=>cmd('fwd')],['home','خانه',()=>cmd('home')],['tabs','تب‌ها',overview],['menu','ابزارها',menu]]){const b=el('button',{innerHTML:ic(n)+l,onclick:f});dock.append(b)}document.body.append(dock);
})();
