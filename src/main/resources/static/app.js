'use strict';
const $=id=>document.getElementById(id);
const esc=s=>String(s??'').replace(/[&<>"']/g,c=>({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]));
const label=s=>({OPEN:'Open',IN_PROGRESS:'In progress',RESOLVED:'Resolved',HIGH:'High',MEDIUM:'Medium',LOW:'Low'}[s]||s);
let tickets=[],editing=null,seq=0,searchTimer,noticeTimer;
async function api(path='',options={}) {
  const res=await fetch('/api/tickets'+path,{...options,headers:{'Content-Type':'application/json',...(options.headers||{})}});
  if(!res.ok){let message='Request failed ('+res.status+')';try{const b=await res.json();message=b.message||message;if(b.fields)message+=': '+Object.entries(b.fields).map(([k,v])=>k+' '+v).join(', ')}catch{}throw new Error(message)}
  return res.status===204?null:res.json();
}
function notice(text){$('notice').textContent=text;$('notice').classList.add('active');clearTimeout(noticeTimer);noticeTimer=setTimeout(()=>$('notice').classList.remove('active'),3000)}
async function load(){
 const token=++seq,qs=new URLSearchParams();
 if($('search').value.trim())qs.set('q',$('search').value.trim());
 if($('status').value)qs.set('status',$('status').value);
 if($('priority').value)qs.set('priority',$('priority').value);
 try{
  const [data,stats]=await Promise.all([api('?'+qs),api('/stats')]);if(token!==seq)return;
  tickets=data;$('error').textContent='';$('summary').textContent=data.length+' of '+stats.total+' tickets · '+stats.highPriorityActive+' urgent active';
  $('metrics').innerHTML=Object.entries({Total:stats.total,Open:stats.open,'In progress':stats.inProgress,Resolved:stats.resolved}).map(([k,v])=>'<article class="metric"><span>'+k+'</span><strong>'+v+'</strong></article>').join('');
  $('results').innerHTML=data.length?'<div class="table"><table><thead><tr><th>Ticket</th><th>Requester</th><th>Priority</th><th>Status</th><th>Created</th><th></th></tr></thead><tbody>'+data.map(t=>'<tr><td><button class="title-button" data-id="'+t.id+'">'+esc(t.title)+'</button></td><td>'+esc(t.requester)+'</td><td><span class="badge '+t.priority+'">'+label(t.priority)+'</span></td><td><span class="badge '+t.status+'">'+label(t.status)+'</span></td><td>'+new Date(t.createdAt).toLocaleDateString('en-US')+'</td><td><button class="secondary" data-id="'+t.id+'">Edit</button></td></tr>').join('')+'</tbody></table></div>':'<div class="empty">No matching tickets. Add a ticket or change your filters.</div>';
 }catch(e){if(token===seq)$('error').textContent=e.message}
}
function editor(t){editing=t?.id??null;$('dialogTitle').textContent=t?'Edit ticket':'New ticket';$('title').value=t?.title??'';$('requester').value=t?.requester??'';$('desc').value=t?.description??'';$('editPriority').value=t?.priority??'MEDIUM';$('editStatus').value=t?.status??'OPEN';$('delete').hidden=!t;$('formError').textContent='';$('editor').showModal()}
$('new').onclick=()=>editor();$('cancel').onclick=$('close').onclick=()=>$('editor').close();
$('results').onclick=e=>{const b=e.target.closest('[data-id]');if(b)editor(tickets.find(t=>t.id===Number(b.dataset.id)))};
$('form').onsubmit=async e=>{e.preventDefault();$('save').disabled=true;$('formError').textContent='';try{
 const request={title:$('title').value.trim(),requester:$('requester').value.trim(),description:$('desc').value.trim(),priority:$('editPriority').value,status:$('editStatus').value};
 await api(editing?'/'+editing:'',{method:editing?'PUT':'POST',body:JSON.stringify(request)});
 $('editor').close();notice(editing?'Ticket updated':'Ticket created');await load();
 }catch(e){$('formError').textContent=e.message}finally{$('save').disabled=false}};
$('delete').onclick=async()=>{if(!confirm('Delete this ticket?'))return;try{await api('/'+editing,{method:'DELETE'});$('editor').close();notice('Ticket deleted');await load()}catch(e){$('formError').textContent=e.message}};
$('search').oninput=()=>{clearTimeout(searchTimer);searchTimer=setTimeout(load,200)};$('status').onchange=$('priority').onchange=load;
$('demo').onclick=async()=>{if(!confirm('Add three fictional sample tickets?'))return;$('demo').disabled=true;try{for(const [title,description,requester,priority,status] of [['Account login issue','Unable to access the account.','Demo User A','HIGH','OPEN'],['Printer connection','Office printer is not responding.','Demo User B','MEDIUM','IN_PROGRESS'],['Update profile','Requested a profile update.','Demo User C','LOW','RESOLVED']])await api('',{method:'POST',body:JSON.stringify({title,description,requester,priority,status})});notice('Sample tickets added')}catch(e){notice(e.message)}finally{$('demo').disabled=false;await load()}};
load();
