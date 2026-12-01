(function(){
var V=[
['الشيخ الشعراوي (القناة الرسمية)',[
['0JssvITJB_o','قصة هود عليه السلام مع قوم عاد'],
['0WLzczVmwac','قصة موسى عليه السلام والسحرة وفرعون'],
['1tLwJKRsUqg','قصة إبراهيم عليه السلام وبداية التوحيد'],
['9ggAb0QOcHk','قصة يوسف عليه السلام كاملة']]],
['الشيخ مشاري العفاسي (قناته)',[
['X2YnP50cwNU','سورة البقرة كاملة'],
['1aVyCjtNhho','سورة النور، تسجيل نادر من تلفزيون الكويت']]],
['الشيخ ماهر المعيقلي',[
['L8WFKEWS5dU','تلاوة خاشعة من أواخر سورة الحشر']]],
['الشيخ عبد الباسط عبد الصمد',[
['y20zdny71Yc','تلاوة نادرة لسورة غافر'],
['ovZNLH-QVHk','قصار السور'],
['2imAomihXXM','تلاوة من شيكاغو']]]
];
var root=document.getElementById('vlist');if(!root)return;
var h='';V.forEach(function(g,gi){h+='<h3 class="vh">'+g[0]+'</h3><div class="vgrid">';g[1].forEach(function(v){h+='<div class="vcard" data-id="'+v[0]+'"><div class="vth" style="background-image:url(https://i.ytimg.com/vi/'+v[0]+'/hqdefault.jpg)"><span class="vplay">▶</span></div><b>'+v[1]+'</b></div>'});h+='</div>'});
root.innerHTML=h;
var box=document.getElementById('vplayer');
root.addEventListener('click',function(e){var c=e.target.closest('.vcard');if(!c)return;var id=c.getAttribute('data-id');
 box.innerHTML='<div class="vframe"><iframe src="https://www.youtube-nocookie.com/embed/'+id+'?autoplay=1&playsinline=1&rel=0&modestbranding=1" allow="autoplay; encrypted-media; picture-in-picture; fullscreen" allowfullscreen referrerpolicy="strict-origin-when-cross-origin"></iframe></div><div class="vcap"><b>'+c.querySelector('b').textContent+'</b><small>إذا ظهرت رسالة خطأ في الفيديو اضغط <a href="https://www.youtube.com/watch?v='+id+'" target="_blank" rel="noopener">فتحه في يوتيوب</a></small></div><button class="ghost" id="vclose">إغلاق الفيديو</button>';
 box.style.display='block';box.scrollIntoView({behavior:'smooth',block:'start'});
 document.getElementById('vclose').onclick=function(){box.innerHTML='';box.style.display='none'}});
})();
