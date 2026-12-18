import { CreateMLCEngine } from "https://esm.run/@mlc-ai/web-llm";

const $ = id => document.getElementById(id);
let engine = null, busy = false, lastAnswer = "";
const MODEL = "Qwen2.5-0.5B-Instruct-q4f16_1-MLC";
function status(s){$("status").textContent=s}
function bubble(text,who){const d=document.createElement("div");d.className="bubble "+who;d.textContent=text;$("chat").appendChild(d);$("chat").scrollTop=$("chat").scrollHeight;return d}
async function loadAI(){
 if(engine)return;
 if(!("gpu" in navigator)){ $("modelStatus").textContent="ဒီ Browser တွင် WebGPU မရှိပါ။ Chrome/Edge WebGPU support ရှိသော စက်ဖြင့်စမ်းပါ။";return;}
 $("load").disabled=true;status("Model ပြင်ဆင်နေသည်…");
 try{
  engine=await CreateMLCEngine(MODEL,{initProgressCallback:p=>{$("modelStatus").textContent=p.text||"Model download လုပ်နေသည်…";}});
  $("modelStatus").textContent="AI အသင့်ဖြစ်ပါပြီ။";status("AI အသင့်");
 }catch(e){$("modelStatus").textContent="AI စတင်မရပါ: "+e.message;status("အမှား");engine=null;}
 finally{$("load").disabled=false;}
}
$("load").addEventListener("click",loadAI);
async function send(){
 const q=$("prompt").value.trim();if(!q||busy)return;
 if(!engine){await loadAI();if(!engine)return;}
 $("prompt").value="";bubble(q,"user");const out=bubble("စဉ်းစားနေသည်…","bot");busy=true;$("send").disabled=true;status("စဉ်းစားနေသည်…");
 try{
  const r=await engine.chat.completions.create({messages:[{role:"system",content:"You are Master job, a helpful assistant. Reply in Burmese when the user writes Burmese. Be accurate and concise."},{role:"user",content:q}],temperature:0.7,max_tokens:512});
  lastAnswer=r.choices?.[0]?.message?.content||"အဖြေမရရှိပါ။";out.textContent=lastAnswer;status("အသင့်");
 }catch(e){out.textContent="AI အမှား: "+e.message;status("အမှား");}
 finally{busy=false;$("send").disabled=false;}
}
$("send").addEventListener("click",send);
$("prompt").addEventListener("keydown",e=>{if(e.key==="Enter"&&!e.shiftKey){e.preventDefault();send();}});
$("clear").addEventListener("click",()=>{$("chat").replaceChildren();lastAnswer="";});
function voices(){
 const list=speechSynthesis.getVoices();const sel=$("voice");sel.replaceChildren(new Option("Default voice",""));
 list.forEach(v=>sel.add(new Option(`${v.name} — ${v.lang}`,v.name)));
}
if("speechSynthesis" in window){voices();speechSynthesis.onvoiceschanged=voices;}
$("speak").addEventListener("click",()=>{if(!lastAnswer)return;if(!("speechSynthesis" in window)){alert("ဒီ Browser မှာ Text-to-Speech မရှိပါ");return;}speechSynthesis.cancel();const u=new SpeechSynthesisUtterance(lastAnswer);const v=speechSynthesis.getVoices().find(x=>x.name===$("voice").value);if(v)u.voice=v;u.lang="my-MM";speechSynthesis.speak(u);});
if("serviceWorker" in navigator)window.addEventListener("load",()=>navigator.serviceWorker.register("./sw.js").catch(()=>{}));
