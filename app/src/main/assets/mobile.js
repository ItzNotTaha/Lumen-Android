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
['find','جستجو در صفحه',()=>cmd('find')],['star','نشانک',()=>cmd('star')],['time','تاریخچه',()=>cmd('history')],['down','دانلودها',()=>cmd('downloads')],['set','تنظیمات',()=>cmd('settings')],
['img','پس‌زمینه‌ها',walls],['read','یادداشت',notes],['plus','ماشین‌حساب',calc],['moon','رمزساز',pass],['time','تایمر',timer],['star','بازی مار',snake],['plus','آزمایشگاه',lab]].map(btn));box.append(g);sheet.classList.remove('hide')}
function overview(){box.innerHTML='';for(const t of tabs){const r=el('div',{className:'t'}),s=el('span',{textContent:t.title||'تب جدید'}),x=el('button',{textContent:'×'});s.onclick=()=>{shut();activate(t)};x.onclick=()=>{closeTab(t);setTimeout(overview,250)};r.append(s,x);box.append(r)}
const n=el('div',{className:'g'});n.append(btn(['plus','تب جدید',()=>newTab()]));box.append(n);sheet.classList.remove('hide')}
const open_=(...n)=>{box.innerHTML='';box.append(...n);sheet.classList.remove('hide')};
const field=(p={})=>el('input',{...p,style:'width:100%;padding:14px;border-radius:16px;background:#8882;margin-bottom:10px;max-width:none'});
const big=(t,f)=>el('button',{textContent:t,onclick:f,style:'padding:12px 20px;border-radius:16px;background:#6a5cff;color:#fff;margin:4px'});
function walls(){const g=el('div',{className:'g'});for(let i=1;i<=12;i++)g.append(el('img',{src:'wall/'+i+'.jpg',loading:'lazy',style:'width:100%;height:120px;object-fit:cover;border-radius:14px',onclick:()=>{S.photo='w'+i;apply();shut()}}));open_(g)}
function notes(){const t=el('textarea',{value:load('note',''),placeholder:'اینجا بنویس، خودکار ذخیره می‌شه',style:'width:100%;height:45vh;padding:14px;border-radius:16px;background:#8882;border:0;color:inherit;font:inherit'});t.oninput=()=>save('note',t.value);open_(t)}
function calc(){const i=field({placeholder:'12*(5+3)',dir:'ltr',inputMode:'tel'}),o=el('h2',{dir:'ltr'});i.oninput=()=>{try{o.textContent=/^[\d+\-*/(). ]+$/.test(i.value)?Function('return '+i.value)():''}catch{}};open_(i,o)}
function pass(){const o=field({readOnly:true,dir:'ltr'}),make=()=>o.value=[...crypto.getRandomValues(new Uint32Array(16))].map(n=>'abcdefghjkmnpqrstuvwxyzABCDEFGHJKLMNPQRSTUVWXYZ23456789!@#$%'[n%60]).join('');make();open_(o,big('رمز جدید',make),big('کپی',()=>Android.tool('copy',o.value)))}
let tm;function timer(){const i=field({type:'number',placeholder:'چند دقیقه؟'}),o=el('h2',{textContent:''});open_(i,big('شروع',()=>{clearInterval(tm);const end=Date.now()+i.value*60000;tm=setInterval(()=>{const s=Math.max(0,Math.round((end-Date.now())/1000));o.textContent=Math.floor(s/60)+':'+String(s%60).padStart(2,'0');if(!s){clearInterval(tm);navigator.vibrate?.(800);o.textContent='وقت تموم شد'}},500)}),o)}
let game;function snake(){clearInterval(game);const N=15,cv=el('canvas',{width:300,height:300,style:'display:block;margin:auto;background:#111;border-radius:14px;touch-action:none'}),o=el('h3'),g=cv.getContext('2d');let s=[[7,7]],d=[1,0],last=d,f=[3,3],a;
cv.ontouchstart=e=>a=e.touches[0];cv.ontouchend=e=>{const b=e.changedTouches[0],x=b.clientX-a.clientX,y=b.clientY-a.clientY,n=Math.abs(x)>Math.abs(y)?[Math.sign(x),0]:[0,Math.sign(y)];if((n[0]||n[1])&&(n[0]+last[0]||n[1]+last[1]))d=n};
game=setInterval(()=>{if(sheet.classList.contains('hide')||!cv.isConnected)return clearInterval(game);last=d;const h=[(s[0][0]+d[0]+N)%N,(s[0][1]+d[1]+N)%N];if(s.some(p=>p+''===h+'')){clearInterval(game);o.textContent='باختی! امتیاز: '+(s.length-1);return}s.unshift(h);if(h+''===f+''){do f=[Math.random()*N|0,Math.random()*N|0];while(s.some(p=>p+''===f+''))}else s.pop();g.clearRect(0,0,300,300);g.fillStyle='#7cf7ff';s.forEach(p=>g.fillRect(p[0]*20,p[1]*20,18,18));g.fillStyle='#ff5fc4';g.fillRect(f[0]*20,f[1]*20,18,18);o.textContent='امتیاز: '+(s.length-1)},170);open_(cv,o,big('از اول',snake))}
function lab(){
const vid="document.querySelectorAll('video').forEach(v=>",css=(id,t)=>`var e=document.getElementById('${id}');if(e)e.remove();else{e=document.createElement('style');e.id='${id}';e.textContent=${JSON.stringify(t)};document.documentElement.append(e)}`;
const list=[
['fwd','ویدیو تندتر',vid+"v.playbackRate=Math.min(4,v.playbackRate+.25))"],
['back','ویدیو کندتر',vid+"v.playbackRate=Math.max(.25,v.playbackRate-.25))"],
['time','تکرار ویدیو',vid+"v.loop=!v.loop)"],
['down','۱۰ ثانیه جلو',vid+"v.currentTime+=10)"],
['find','حذف مزاحم',"alert('روی هر چیز مزاحم بزن تا پاک شود');document.addEventListener('click',e=>{e.preventDefault();e.stopPropagation();e.target.remove()},{capture:true,once:true})"],
['share','آزاد کردن کپی',css('lm-copy','*{-webkit-user-select:text!important;user-select:text!important}')+";['copy','contextmenu','selectstart'].forEach(n=>addEventListener(n,e=>e.stopPropagation(),true))"],
['read','فونت درشت‌خوان',css('lm-font','body,p,li,a,span,div{font-family:Tahoma,sans-serif!important;line-height:1.9!important}')],
['moon','فیلتر نور آبی',"var d=document.getElementById('lm-warm');if(d)d.remove();else{d=document.createElement('div');d.id='lm-warm';d.style.cssText='position:fixed;inset:0;background:#ff8a0030;pointer-events:none;z-index:2147483647';document.documentElement.append(d)}"],
['img','سیاه‌وسفید',css('lm-gray','html{filter:grayscale(1)!important}')],
['menu','تمرکز بدون عکس',css('lm-focus','img,video,iframe,aside{display:none!important}')],
['set','ویرایش متن صفحه',"document.designMode=document.designMode==='on'?'off':'on'"],
['star','دیدن رمز',"document.querySelectorAll('input[type=password]').forEach(i=>i.type='text')"],
['scroll','برو آخر صفحه',"scrollTo({top:document.body.scrollHeight,behavior:'smooth'})"],
['home','برو اول صفحه',"scrollTo({top:0,behavior:'smooth'})"],
['time','تازه‌سازی ۳۰ ثانیه بعد',"if(confirm('۳۰ ثانیه دیگر صفحه تازه شود؟'))setTimeout(()=>location.reload(),30000)"],
['pdf','زمان مطالعه',"var n=document.body.innerText.trim().split(/\\s+/).length;alert(n+' کلمه، حدود '+Math.ceil(n/200)+' دقیقه')"]];
const g=el('div',{className:'g'});g.append(...list.map(([i,l,c])=>btn([i,l,()=>cur.view&&/^http/.test(cur.url)?run(c):alert('اول یک سایت باز کن')])));open_(g)}
const dock=el('div',{id:'dock'});for(const [n,l,f] of [['back','عقب',()=>cmd('back')],['fwd','جلو',()=>cmd('fwd')],['home','خانه',()=>cmd('home')],['tabs','تب‌ها',overview],['menu','ابزارها',menu]]){const b=el('button',{innerHTML:ic(n)+l,onclick:f});dock.append(b)}document.body.append(dock);
})();
