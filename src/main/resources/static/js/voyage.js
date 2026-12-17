const {path,f,d,name:username,units,assessment:a,report:r,question,choices,n}=state
const esc=x=>String(x).replaceAll('&','&amp;').replaceAll('<','&lt;').replaceAll('>','&gt;').replaceAll('"','&quot;')
const t=(ru,kk,en)=>({ru,kk,en}[f.lang]||en)
const labels={
 dashboard:t('Мой океан','Менің мұхитым','Dashboard'),'ocean-map':t('Карта океана','Мұхит картасы','Ocean map'),
 worlds:t('Миры','Әлемдер','Worlds'),practice:t('Практика','Жаттығу','Practice'),
 shop:t('Магазин','Дүкен','Shop'),home:t('Домик Олли','Оллидің үйі',"Ollie's home"),
 inventory:t('Инвентарь','Заттар','Inventory'),profile:t('Профиль','Профиль','Profile'),
 settings:t('Настройки','Баптаулар','Settings'),achievements:t('Достижения','Жетістіктер','Achievements'),
 'daily-quests':t('Цель дня','Күндік мақсат','Daily goal'),leaderboard:t('Рейтинг','Рейтинг','Leaderboard'),
 vocabulary:t('Словарь','Сөздік','Vocabulary'),grammar:t('Грамматика','Грамматика','Grammar'),
 listening:t('Аудирование','Тыңдалым','Listening'),reading:t('Чтение','Оқылым','Reading'),
 writing:t('Письмо','Жазылым','Writing'),speaking:t('Устная речь','Айтылым','Speaking'),
 quizzes:t('Тесты','Тесттер','Quizzes'),results:t('История','Тарих','History'),onboarding:t('Знакомство','Танысу','Introduction'),
 'placement-test':t('Диагностика','Деңгейді анықтау','Placement test'),
 'placement-result':t('Мой уровень','Менің деңгейім','My level'),foundation:t('Первые шаги','Алғашқы қадамдар','First steps')
}
const levels=['A1','A2','B1','B2','C1','C2'], worlds=['Bubble Beach','Coral Garden','Ocean Kingdom','Crystal Depths','Lost Atlantis','Legendary Ocean']
const skills=['vocabulary','grammar','reading','listening']
const goals=['travel','study','career'],goalText=[t('Путешествия','Саяхат','Travel'),t('Учёба','Оқу','Study'),t('Карьера','Мансап','Career')]
const next=t('Продолжить','Жалғастыру','Continue'),retry=t('Попробуй ещё раз','Қайта байқап көр','Try again'),check=t('Проверить','Тексеру','Check')
const intro=t('Вводная практика','Кіріспе жаттығу','Introductory practice'),soon=t('Курс в разработке','Курс әзірленуде','Course in development')
const image=(src,cls='')=>`<img alt="" class="${cls}" src="/css/${src}.svg">`
const ollie=(m='cheerful')=>image(m,'ollie')
const link=(url,title=labels[url],c='')=>`<a href="/${url}" class="${url===path?'here ':''}${c}">${title}</a>`
const links=list=>list.map(x=>link(x)).join('')
const token=document.querySelector('[name=csrf]').content
const hidden=(k,v)=>`<input type="hidden" name="${k}" value="${esc(v)}">`
const post=(url,inside,params={})=>`<form method="post" action="/${url}">${hidden('_csrf',token)}${Object.entries(params).map(([k,v])=>hidden(k,v)).join('')}${inside}</form>`
const button=(text,key='',val='')=>`<button class="cta" name="${key}" value="${val}">${text}</button>`
const lang=['kk','ru','en'].map(l=>`<a class="${l===f.lang?'here':''}" href="?locale=${l}">${l==='kk'?'KZ':l.toUpperCase()}</a>`).join('')
const params=new URLSearchParams(location.search)
const bad=params.has('retry')
const idx=Math.min(d.step,29),world=levels.indexOf(f.course),start=world<2?'foundation':d.step===30?'practice':'lesson/'+idx
const progress=(v,max)=>`<progress max="${max}" value="${v}"></progress>`
const stats=`<div class="stats"><b>${image('PearlRewardProp')} ${d.pearls}</b><b>${d.xp} XP</b><b>${d.streak} ${t('дн.','күн','days')}</b></div>`
const hero=(body,art=0,m='cheerful')=>`<section class="hero" style="--art:url(/css/reef${art}.svg)"><div>${body}</div>${ollie(m)}${image('BubbleClusterProp','bubbles')}</section>`
const panel=(title,body)=>`<section class="panel"><h2>${title}</h2>${body}</section>`
const options=(list,key='choice')=>list.map((x,i)=>`<label class="answer"><input required type="radio" ${state.selected===i?"checked":""} name="${key}" value="${key==='choice'?i:esc(x)}"><span>${esc(x)}</span></label>`).join('')
const testLink=post('begin',button(labels['placement-test'],'mode','test'),{goal:f.goal||'study',target:f.target||1})
const course=(level,title)=>post('course',button(title),{level})
const daily=`<strong>${state.today} / ${f.target}</strong> ${t('заданий сегодня','бүгінгі тапсырма','tasks today')}${progress(state.today,f.target)}<p>${state.daily?'✓ ':''}${t('Заверши риф B1','B1 рифін аяқта','Complete a B1 reef')} · +100 XP</p>`
const advice=[t('Повтори упражнения на слух','Тыңдалымды қайтала','Practise listening'),t('Прочитай короткий текст','Қысқа мәтінді оқы','Read a short passage'),t('Потренируй ответ для интервью','Сұхбатқа жауап бер','Practise an interview response')]
const achievements=[d.step>0?t('Первый ответ','Алғашқы жауап','First answer'):'',d.step>=3?units[Math.floor(d.step/3)-1]:'',d.owned?t('Коллекционер','Жинаушы','Collector'):'',d.step===30?'Ocean Kingdom':''].filter(Boolean)
function chart(){
 if(!a)return testLink
 const scores=a.scores.split(',').map(Number)
 return skills.map((s,i)=>`<p>${labels[s]} · ${scores[i]}% ${scores[i]===Math.max(...scores)?t('Сильная сторона','Күшті дағды','Strength'):''}${progress(scores[i],100)}</p>`).join('')+link(skills[scores.indexOf(Math.min(...scores))],t('Повторить','Қайталау','Review')+' → '+labels[skills[scores.indexOf(Math.min(...scores))]])
}
function dashboard(){
 let g=goals.indexOf(f.goal)
 return hero(`<small>${f.course} · ${worlds[world]} · ${goalText[g]}</small><h1>${t('Привет','Сәлем','Hi')}, ${esc(username)}!</h1><p>${world<2?intro:units[Math.floor(idx/3)]}</p>${link(start,next+' →','cta')}`,world===2?Math.floor(idx/3):world)+
 `<div class="grid">${panel(link('daily-quests'),daily)}${panel(link('achievements'),stats+achievements.join(' · '))}${panel(labels['placement-result']+' '+(a?.level||''),chart())}${panel(labels.practice,link(['listening','reading','speaking'][g],advice[g]+' →')+`<div class="row">${links(['worlds','leaderboard','inventory'])}</div>`)}</div>`
}
function onboarding(){
 const select=(key,values,names,selected)=>values.map((v,i)=>`<label class="answer"><input type="radio" name="${key}" value="${v}" ${v===selected?'checked':''}><span>${names[i]}</span></label>`).join('')
 return hero(`<small>OLLINGO · 01</small><h1>${t('Я Олли!','Мен Оллимін!','I’m Ollie!')}</h1><p>${t('Выберем цель и темп. Затем я помогу найти твой уровень.','Мақсат пен қарқынды таңдайық. Деңгейіңді анықтауға көмектесемін.','Pick a goal and pace. Then I’ll help find your level.')}</p>`)+
 post('begin',`<div class="grid">${panel(t('Зачем тебе английский?','Ағылшын тілі не үшін керек?','Why learn English?'),select('goal',goals,goalText,f.goal||'study'))}${panel(labels['daily-quests'],select('target',[1,2,3],[1,2,3].map(v=>v+' '+t('зад.','тапсырма','task(s)')),f.target||1))}</div><div class="row">${button(labels['placement-test']+' →','mode','test')}${button(t('Сразу с A1','A1-ден бастау','Start at A1'),'mode','skip')}${f.course?button(t('Сохранить','Сақтау','Save'),'mode','save'):''}</div>`)
}
function player(src){
 return `<div class="player"><audio preload="metadata" src="${src}"></audio><button type="button" class="play" aria-label="Play">▶</button><input type="range" class="seek" min="0" max="100" step=".1" value="0" aria-label="Seek"><output>…</output><select aria-label="Speed">${[.75,1,1.25,1.5,2].map(x=>`<option ${x===1?'selected':''}>${x}×</option>`).join('')}</select><button type="button" class="loop" aria-label="Repeat">↻</button><input class="vol" type="range" min="0" max="1" step=".05" value="1" aria-label="Volume"></div>`
}
function testButtons(){
 const back=n>0?link('placement-test?qIndex='+(n-1),'← '+t('Назад','Артқа','Back')):''
 const finish=t('Завершить досрочно','Ерте аяқтау','Finish early')
 return '<div class="row">'+back+button(next)+'<button type="submit" name="finish" value="true" formnovalidate>'+finish+'</button></div>'
}
function exam(){
 const base=path==='foundation',i=base?f.basics:n
 if(base&&i===12)return hero(`<h1>${intro} ✓</h1>${course('B1',worlds[2]+' →')}`,1,'praise')
 const band=Math.floor(i/5)
 return `<div class="focus">${progress(i+1,base?12:30)}<div class="teacher">${ollie(bad?'curious':'cheerful')}<div><small>${base?f.course:levels[band]+' · '+labels[state.skill]} · ${i+1}</small><h2>${bad?retry:t('Выбери подходящий ответ','Дұрыс жауапты таңда','Choose the best answer')}</h2>${!base?t('10–30 вопросов. Сложность меняется по ответам.','10–30 сұрақ. Қиындық жауапқа байланысты.','10–30 questions. Difficulty adapts to your answers.'):''}</div></div>${state.skill==='listening'?player('/listen'+band+'.wav'):''}<h2>${esc(question)}</h2>${post(path,options(choices)+(base?button(next):testButtons()),base?{n:i}:{n:i,attempt:f.attempt})}</div>`
}
function result(){
 return hero(`<small>${t('Предварительная оценка, не сертификат','Алдын ала баға, сертификат емес','Estimate only, not a certificate')}</small><h1>${a.level} · ${['Beginner','Elementary','Intermediate','Upper-Intermediate','Advanced','Proficiency'][levels.indexOf(a.level)]}</h1><p>${levels.indexOf(a.level)>2?soon+' · '+labels.practice+' B1':a.level==='B1'?units[Math.floor(a.startStep/3)]:intro}</p>${course(a.recommended,next+' → '+worlds[levels.indexOf(a.recommended)])}`,6,'praise')+panel(labels['placement-result'],chart())+`<div class="row">${levels.slice(0,levels.indexOf(a.recommended)).map(l=>course(l,l)).join('')}${testLink}</div>`
}

function map(){
 const icons=['PearlRewardProp','TreasureChestProp','ChallengeGateProp']
 return `<div class="atlas"><div class="maphead"><b>B1 · Ocean Kingdom</b>${link('worlds')} ${d.step}/30 ${link('lesson/'+idx,next+' →','cta')}</div>`+
 units.map((u,i)=>`<section class="island" id="reef${i}" style="background-image:url(/css/reef${i}.svg)">
 <svg viewBox="0 0 640 400" preserveAspectRatio="none"><path d="M320 0 C320 85 130 30 130 120 S520 95 504 209 S187 230 186 313 Q186 362 320 400" fill="none" stroke="#594285" stroke-width="13" opacity=".6"/><path d="M320 0 C320 85 130 30 130 120 S520 95 504 209 S187 230 186 313 Q186 362 320 400" fill="none" stroke="#fff6b9" stroke-width="6" stroke-dasharray="8 9"/></svg>
 <b class="region">${i+1} · ${u}</b>${image('SeaCreatureProp','fish')}${image(i%2?'CoralGardenProp':'MagicalPlantProp','plant')}
 ${icons.map((icon,k)=>{
 const id=i*3+k,locked=id>d.step,current=id===d.step
 const title=(k===2?t('Испытание','Сынақ','Boss challenge'):labels[skills[k]])+' · '+(locked?t('Закрыто','Жабық','Locked'):current?next:'✓')
 return `<a class="point p${k} ${locked?'locked':current?'current':'passed'}" ${locked?'aria-disabled="true"':`href="/lesson/${id}"`} aria-label="${title}">${image(icon)}<i>${locked?'◆':current?'▶':'✓'}</i><span>${title}</span>${current?ollie():''}</a>`
 }).join('')}</section>`).join('')+'</div>'
}
const hints=[
 ['be good at + -ing','I am good at drawing.'],['prefer X to Y','I prefer tea to coffee.'],
 ['be + -ing','We are leaving tomorrow.'],['Past Simple','She visited Rome last year.'],
 ['do / play / go','I do yoga and play tennis.'],['take → took','He took a picture.'],
 ['since / for','Since Monday · for two days'],['-ed / -ing','I felt excited. The trip was exciting.'],
 ['apply for','He applied for a visa.'],['ever','Have you ever tried it?']]
function lesson(){
 const id=r.position,k=id%3,i=Math.floor(id/3)
 if(path.endsWith('result')){
 return hero(`<small>${units[i]} · ${k+1}/3</small><h1>${t('Отличная работа!','Жарайсың!','Well done!')}</h1><h2>+${r.xp} XP · +${r.pearls} ${image('PearlRewardProp','pearl')}</h2>
 <p>${t('Верно','Дұрыс','Correct')} 1/${1+r.errors} · ${Math.round(100/(1+r.errors))}% · ${state.seconds} ${t('сек.','сек.','sec')}</p><p>${t('Ошибок','Қателер','Mistakes')}: ${r.errors}</p>
 ${r.xp&&k===2?`<h3>★ ${units[i]}</h3>`:''}<div class="row">${link(id===29?'worlds':'lesson/'+(id+1),next,'cta')}${link('ocean-map#reef'+i,labels['ocean-map'])}${r.errors?link('lesson/'+id,t('Повторить ошибку','Қатені қайталау','Review mistake')):''}</div>`,i,'praise')
 }
 return `<div class="focus">${progress(k+1,3)}<div class="teacher">${ollie(bad?'curious':'cheerful')}<div><small>${units[i]} · ${k+1}/3</small><h2>${bad?retry:k===1?t('Впиши пропущенное слово','Бос орынды толтыр','Fill in the gap'):t('Выбери ответ','Жауапты таңда','Choose an answer')}</h2>
 ${k===1?`<b>${hints[i][0]}</b> · ${hints[i][1]}`:k===2?t('Финал рифа. Проверь форму слова в контексте.','Рифтің соңғы сынағы. Сөздің түріне назар аудар.','Reef challenge. Check the word form in context.'):t('Найди слово по описанию.','Сипаттамаға сәйкес сөзді тап.','Match the word to its description.')}</div></div>
 <h2 class="prompt">${k===0?image('reef'+i,'thumb'):''}${esc(question)}</h2>
 ${post(path,(k===1?'<input class="write" name="response" autocomplete="off" required autofocus>':options(choices,'response'))+button(check),{token:r.id})}</div>`
}
const items=['CoralGardenProp','MagicalPlantProp','TreasureChestProp','BubbleClusterProp']
const names=[t('Коралл','Маржан','Coral'),t('Водоросли','Балдыр','Seaweed'),t('Сундук','Сандық','Chest'),t('Пузырьки','Көпіршіктер','Bubbles'),t('Кресло','Кресло','Chair'),t('Лампа','Шам','Lamp'),t('Шкаф','Сөре','Bookshelf'),t('Террариум','Террариум','Terrarium'),t('Арфа','Арфа','Harp'),t('Глобус','Глобус','Globe'),t('Жемчужная брошь','Інжу түйреуіш','Pearl brooch')]
function scene(bits){
 return image('room'+((bits>>4)&63),'wall')+ollie('wink')+items.map((x,i)=>bits&(1<<i)?image(x,'object o'+i):'').join('')+(bits&1024?image('PearlRewardProp','brooch'):'')
}
function storePage(){
 return `<div class="row">${links(['home','shop','inventory'])}${stats}</div><div class="store"><div class="room">${scene(d.placed)}</div><div class="shelf"><h2>${labels[path]}</h2>
 ${params.get('status')==='poor'?t('Мало жемчужин','Інжу жеткіліксіз','Not enough pearls'):''}
 ${names.map((x,i)=>{
 const own=d.owned&(1<<i),placed=d.placed&(1<<i)
 if(!own&&path!=='shop')return ''
 return `<div class="product"><button class="preview" data-item="${i}">${x} ◇</button>${post('decorate',button(own?(placed?t('Убрать','Алу','Remove'):t('Поставить','Қою','Place')):t('Купить','Сатып алу','Buy')+' · '+40*(i%4+1)),{item:i})}</div>`
 }).join('')}${!d.owned&&path!=='shop'?link('shop',labels.shop+' →','cta'):''}</div></div>`
}
function library(){
 const i=Math.floor(idx/3)
 switch(path){
 case 'worlds':return `<div class="grid">${worlds.map((x,j)=>`<section class="world" style="background-image:url(/css/reef${[0,4,6,5,9,7][j]}.svg)"><h2>${levels[j]} · ${x}</h2>${j<3?course(levels[j],j<2?intro:labels['ocean-map']):`<b>${soon}</b>`}</section>`).join('')}</div>`
 case 'listening':return panel(labels.listening,`<select id="tracks">${units.map((u,j)=>`<option ${j===i?'selected':''} value="${j}">${u}</option>`).join('')}</select><p>${t('Послушай и повтори вслух','Тыңдап, дауыстап қайтала','Listen and repeat aloud')}</p><div id="deck"></div>`)
 case 'practice':return `<div class="grid">${[...skills,'writing','speaking'].map((s,j)=>link(s,image('reef'+j)+labels[s]+' →','tile')).join('')}</div>`+panel(t('Работа над ошибками','Қателермен жұмыс','Review mistakes'),state.errors.map(k=>link('lesson/'+k,units[Math.floor(k/3)]+' · '+(k%3+1))).join(' / ')||'—')
 case 'reading':return panel(labels.reading,`<article>Eva used to watch dubbed films. One evening she chose a film with subtitles instead. At first she kept pausing to read every word. By the end, she was listening to the actors and barely looking at the text.<h3>What changed?</h3><details><summary>${check}</summary>She became less dependent on subtitles.</details></article>`)
 case 'writing':return panel(labels.writing,`<p>Describe a place you would like to visit and explain why.</p><textarea rows="10"></textarea><output>0</output>`)
 case 'speaking':return panel(labels.speaking,`<h2>Tell me about a skill you learned.</h2><p>${t('Запись остаётся на устройстве до закрытия страницы.','Жазба бет жабылғанша құрылғыда қалады.','Your recording stays on this device until you leave.')}</p><button id="record" class="cta">● ${labels.speaking}</button><div id="voice"></div>`)
 case 'grammar':case 'vocabulary':return panel(labels[path],units.slice(0,i+1).map((u,j)=>`<p>${u} · ${path==='grammar'?hints[j].join(' — '):['Juggling','Subtitles','House swap','Fraud','Surfing','Island','Drums','Mind','Interview','Memorial'][j]} ${link('lesson/'+Math.min(d.step,j*3+(path==='grammar'?1:0)),next+' →')}</p>`).join(''))
 case 'leaderboard':return panel(labels[path],state.leaders.map(([x,v],j)=>`<p>${j+1}. ${esc(x)} · <b>${v} XP</b></p>`).join(''))
 case 'daily-quests':return hero(`<h1>${labels[path]}</h1>${daily}${link(start,next,'cta')}`,5)
 case 'achievements':return hero(`<h1>${labels[path]}</h1>${achievements.map(x=>'<h3>★ '+x+'</h3>').join('')||link(start,next,'cta')}`,9,'praise')
 default:return hero(`<h1>${esc(username)}</h1>${stats}<div class="row">${lang}</div><div class="row">${links(['settings','onboarding','results','quizzes','leaderboard'])}${state.admin?link('admin',t('Управление','Әкімші','Admin')):''}</div>${testLink}${post('logout',button(t('Выйти','Шығу','Sign out')))}`,3,'wink')
 }
}
const focused=path.startsWith('lesson/')||['foundation','placement-test','onboarding','placement-result'].includes(path)
const routes={dashboard,onboarding,'placement-test':exam,foundation:exam,'placement-result':result,'ocean-map':map,home:storePage,shop:storePage,inventory:storePage}
document.title='Ollingo · '+(labels[path]||'English')
document.querySelector('#app').innerHTML=`<header>${link(f.course?'dashboard':'onboarding',image('wink')+'Ollingo','brand')}<nav>${focused?link(path.startsWith('lesson/')?'ocean-map':f.course?'dashboard':'onboarding','× '+t('Выйти','Шығу','Exit')):links(['dashboard','ocean-map','practice','shop','home','profile'])}</nav><div class="row">${lang}</div></header><main>${(routes[path]||(path.startsWith('lesson/')?lesson:library))()}</main>`

const $=x=>document.querySelector(x)
const failure=t('Не удалось загрузить аудио','Аудио жүктелмеді','Audio unavailable')
function initPlayers(){
 document.querySelectorAll('.player').forEach(box=>{
 const get=x=>box.querySelector(x),audio=get('audio'),play=get('.play'),seek=get('.seek'),out=get('output')
 const time=s=>Math.floor(s/60)+':'+String(Math.floor(s%60)).padStart(2,'0')
 const update=()=>{
 if(audio.duration){seek.value=audio.currentTime/audio.duration*100;out.textContent=time(audio.currentTime)+' / '+time(audio.duration)}
 }
 audio.onloadedmetadata=audio.ontimeupdate=update
 audio.onerror=()=>out.textContent=failure
 play.onclick=()=>{if(audio.paused){document.querySelectorAll('audio').forEach(x=>x.pause());audio.play().catch(audio.onerror)}else audio.pause()}
 audio.onplay=()=>play.textContent='Ⅱ'
 audio.onpause=()=>play.textContent='▶'
 get('select').onchange=e=>audio.playbackRate=parseFloat(e.target.value)
 get('.vol').oninput=e=>audio.volume=Number(e.target.value)
 get('.loop').onclick=e=>e.target.classList.toggle('here',audio.loop=!audio.loop)
 seek.oninput=()=>{if(audio.duration)audio.currentTime=audio.duration*seek.value/100}
 update()
 })
}
if($('#tracks')){
 const change=()=>{$('#deck').innerHTML=[7,8].map(num=>`<h3>Ex. ${num}</h3>`+player('/NTE_Int_Aud_U'+String(1+Number($('#tracks').value)).padStart(2,'0')+'_Ex_'+num+'.mp3')).join('');initPlayers()}
 $('#tracks').onchange=change;change()
}else initPlayers()
if($('textarea'))$('textarea').oninput=e=>$('output').textContent=e.target.value.trim().split(/\s+/).filter(Boolean).length
let recorder
if($('#record'))$('#record').onclick=async()=>{
 if(recorder?.state==='recording'){recorder.stop();return}
 try{
 const stream=await navigator.mediaDevices.getUserMedia({audio:true})
 recorder=new MediaRecorder(stream)
 recorder.ondataavailable=e=>{$('#voice').innerHTML=player(URL.createObjectURL(e.data));initPlayers()}
 recorder.onstop=()=>{stream.getTracks().forEach(x=>x.stop());$('#record').textContent='● '+labels.speaking}
 recorder.start();$('#record').textContent='■'
 }catch{$('#voice').textContent=t('Микрофон недоступен','Микрофон қолжетімсіз','Microphone unavailable')}
}
document.querySelectorAll('.preview').forEach(b=>b.onclick=()=>{
 $('.room').innerHTML=scene(d.placed^(1<<Number(b.dataset.item)))
 $('.room').scrollIntoView({block:'nearest'})
})
if($('.atlas')){
 $('.atlas').insertAdjacentHTML('afterend',link('dashboard','← '+labels.dashboard,'return'))
 if($('.current')&&!location.hash&&idx>2)$('.current').scrollIntoView({block:'center'})
}
if(path==='onboarding'&&!f.course){
 $('nav').innerHTML=post('logout',button(t('Выйти','Шығу','Sign out')))
 if(f.attempt&&!a)$('main').insertAdjacentHTML('afterbegin',link('placement-test',next+' · '+labels['placement-test'],'cta'))
 if(a)$('main').insertAdjacentHTML('afterbegin',link('placement-result',labels['placement-result'],'cta'))
}
if(path==='settings'){
 $('main').innerHTML=panel(labels.settings,'<div class="row">'+lang+'</div>')+onboarding().split('</section>').slice(1).join('</section>')
}
if(path==='foundation'&&params.has('good'))$('.focus')?.insertAdjacentHTML('afterbegin','<b>✓ '+t('Правильно!','Дұрыс!','Correct!')+'</b>')

if(path==='placement-test'){
 document.querySelector('form[action="/placement-test"]').addEventListener('submit',event=>{
  if(event.submitter?.name!=='finish')return
  const count=state.answered+Number(n===state.answered&&event.target.querySelector('input[name=choice]:checked')!==null)
  const message=count>=5
   ?t('Завершить тест? Уровень определим по твоим ответам. Пропущенные вопросы не считаются ошибками.','Тестті аяқтаймыз ба? Деңгей жауаптарың бойынша анықталады. Жауапсыз сұрақтар қате саналмайды.','Finish now? Only answered questions count towards your estimate.')
   :t('Для оценки нужно 5 ответов. Завершить без оценки и перейти в кабинет?','Бағалау үшін 5 жауап қажет. Бағалаусыз аяқтап, жеке кабинетке өту керек пе?','Five answers are needed for an estimate. Finish without a score and open your dashboard?')
  if(!confirm(message))event.preventDefault()
 })
}
