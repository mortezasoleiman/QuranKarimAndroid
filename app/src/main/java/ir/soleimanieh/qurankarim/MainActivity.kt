package ir.soleimanieh.qurankarim

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private val forest=Color(0xFF123D32); private val green=Color(0xFF1E6651); private val gold=Color(0xFFD6B66C); private val cream=Color(0xFFF7F4EC); private val ink=Color(0xFF26352F)
data class Surah(val number:Int,val name:String,val count:Int,val kind:String)
private val names="الفاتحة|البقرة|آل‌عمران|النساء|المائدة|الأنعام|الأعراف|الأنفال|التوبة|یونس|هود|یوسف|الرعد|ابراهیم|الحجر|النحل|الإسراء|الکهف|مریم|طه|الأنبیاء|الحج|المؤمنون|النور|الفرقان|الشعراء|النمل|القصص|العنکبوت|الروم|لقمان|السجدة|الأحزاب|سبأ|فاطر|یس|الصافات|ص|الزمر|غافر|فصلت|الشوری|الزخرف|الدخان|الجاثیة|الأحقاف|محمد|الفتح|الحجرات|ق|الذاریات|الطور|النجم|القمر|الرحمن|الواقعة|الحدید|المجادلة|الحشر|الممتحنة|الصف|الجمعة|المنافقون|التغابن|الطلاق|التحریم|الملک|القلم|الحاقة|المعارج|نوح|الجن|المزمل|المدثر|القیامة|الإنسان|المرسلات|النبأ|النازعات|عبس|التکویر|الانفطار|المطففین|الانشقاق|البروج|الطارق|الأعلی|الغاشیة|الفجر|البلد|الشمس|اللیل|الضحی|الشرح|التین|العلق|القدر|البینة|الزلزلة|العادیات|القارعة|التکاثر|العصر|الهمزة|الفیل|قریش|الماعون|الکوثر|الکافرون|النصر|المسد|الإخلاص|الفلق|الناس".split("|")
private val counts=listOf(7,286,200,176,120,165,206,75,129,109,123,111,43,52,99,128,111,110,98,135,112,78,118,64,77,227,93,88,69,60,34,30,73,54,45,83,182,88,75,85,54,53,89,59,37,35,38,29,18,45,60,49,62,55,78,96,29,22,24,13,14,11,11,18,12,12,30,52,52,44,28,28,20,56,40,31,50,40,46,42,29,19,36,25,22,17,19,26,30,20,15,21,11,8,8,19,5,8,8,11,11,8,3,9,5,4,7,3,6,3,5,4,7,6)
private val surahs=names.mapIndexed { i,n -> Surah(i+1,n,counts[i],if(i in listOf(1,2,3,4,7,8,21,23,32,46,47,48,54,56,57,58,59,60,61,62,63,64,65,75,97,98,99,105,109)) "مدنی" else "مکی") }
private fun pn(n:Int)=n.toString().map { "۰۱۲۳۴۵۶۷۸۹"[it-'0'] }.joinToString("")
private enum class Page { HOME, READER, BOOKMARKS, SETTINGS }
class MainActivity:ComponentActivity(){override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);setContent{App(this)}}}
@Composable private fun App(ctx:Context){
 val prefs=remember{ctx.getSharedPreferences("quran",Context.MODE_PRIVATE)}
 var page by remember{mutableStateOf(Page.HOME)}; var back by remember{mutableStateOf(Page.HOME)}
 var current by remember{mutableStateOf(surahs[0])}; var query by remember{mutableStateOf("")}
 var trans by remember{mutableStateOf(prefs.getString("translation","فولادوند")?:"فولادوند")}
 var showTrans by remember{mutableStateOf(true)}
 var marks by remember{mutableStateOf(prefs.getStringSet("marks",emptySet())?.toSet()?:emptySet())}
 MaterialTheme(colorScheme=lightColorScheme(primary=green,secondary=gold,background=cream,surface=Color.White)){
 CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl){ Surface(Modifier.fillMaxSize(),color=cream){
 when(page){
 Page.HOME -> Column { Column(Modifier.fillMaxWidth().background(forest).padding(20.dp),horizontalAlignment=Alignment.CenterHorizontally){
 Text("﷽",color=gold,fontSize=36.sp); Text("قرآن کریم",color=Color.White,fontSize=28.sp,fontWeight=FontWeight.Bold); Text("متن قرآن همراه با ترجمه‌های فارسی",color=gold)
 Row(Modifier.padding(top=16.dp),horizontalArrangement=Arrangement.spacedBy(12.dp)){Text("نشان‌شده‌ها",Modifier.clickable{page=Page.BOOKMARKS}.background(green,RoundedCornerShape(12.dp)).padding(12.dp),color=Color.White);Text("تنظیمات",Modifier.clickable{back=Page.HOME;page=Page.SETTINGS}.background(green,RoundedCornerShape(12.dp)).padding(12.dp),color=Color.White)}
 }
 OutlinedTextField(query,{query=it},Modifier.fillMaxWidth().padding(12.dp),placeholder={Text("جست‌وجوی سوره")},leadingIcon={Icon(Icons.Default.Search,null)},singleLine=true)
 LazyColumn(contentPadding=PaddingValues(12.dp)){items(surahs.filter{it.name.contains(query)||pn(it.number).contains(query)||it.number.toString()==query}){s->
 Card(Modifier.fillMaxWidth().padding(bottom=8.dp).clickable{current=s;page=Page.READER},shape=RoundedCornerShape(14.dp)){Row(Modifier.padding(15.dp),verticalAlignment=Alignment.CenterVertically){Text(pn(s.number),color=green,fontWeight=FontWeight.Bold);Spacer(Modifier.width(14.dp));Column(Modifier.weight(1f)){Text(s.name,color=ink,fontSize=18.sp,fontWeight=FontWeight.SemiBold);Text("${pn(s.count)} آیه · ${s.kind}",color=Color.Gray,fontSize=12.sp)};Text("❖",color=gold)}}}}
 }
 Page.READER -> Reader(ctx,current,trans,showTrans,{showTrans=it},marks,{page=Page.HOME},{key->marks=if(key in marks)marks-key else marks+key;prefs.edit().putStringSet("marks",marks).apply()},{back=Page.READER;page=Page.SETTINGS})
 Page.BOOKMARKS -> Column { Top("نشان‌شده‌ها"){page=Page.HOME}; if(marks.isEmpty()) Box(Modifier.fillMaxSize(),contentAlignment=Alignment.Center){Text("هنوز آیه‌ای نشان‌گذاری نشده است.")} else LazyColumn { items(marks.toList().sorted()){key->val s=surahs.firstOrNull{it.number==key.substringBefore(":").toIntOrNull()}?:surahs[0];Text("سوره ${s.name} · آیه ${key.substringAfter(":")}",Modifier.fillMaxWidth().clickable{current=s;page=Page.READER}.padding(16.dp),color=ink)} } }
 Page.SETTINGS -> Column { Top("تنظیمات"){page=back}; Text("ترجمه پیش‌فرض",Modifier.padding(18.dp),color=ink,fontSize=18.sp); listOf("فولادوند","مکارم شیرازی","الهی قمشه‌ای","انصاریان").forEach{n->Row(Modifier.fillMaxWidth().clickable{trans=n;prefs.edit().putString("translation",n).apply()}.padding(horizontal=16.dp,vertical=8.dp),verticalAlignment=Alignment.CenterVertically){RadioButton(trans==n,{trans=n;prefs.edit().putString("translation",n).apply()});Text(n,color=ink)}};Text("متن عربی: Tanzil Uthmani. ترجمه‌ها برای استفاده غیرتجاری هستند و جایگزین متن عربی قرآن نیستند.",Modifier.padding(18.dp),color=Color.Gray);Text("منابع: tanzil.net/docs/Text_License و tanzil.net/trans/",Modifier.padding(18.dp),color=green)}
 }
 }}
 }
}
@Composable private fun Reader(ctx:Context,s:Surah,tr:String,show:Boolean,onShow:(Boolean)->Unit,marks:Set<String>,back:()->Unit,toggle:(String)->Unit,settings:()->Unit){
 var verses by remember(s.number,tr){mutableStateOf(emptyList<QuranVerse>())};var loading by remember(s.number,tr){mutableStateOf(true)};var err by remember(s.number,tr){mutableStateOf<String?>(null)};var q by remember(s.number){mutableStateOf("")}
 LaunchedEffect(s.number,tr){loading=true;try{verses=withContext(Dispatchers.IO){QuranData.loadSurah(ctx,s.number,tr)}}catch(e:Exception){err=e.message};loading=false}
 Column { Row(Modifier.fillMaxWidth().background(forest).padding(15.dp),verticalAlignment=Alignment.CenterVertically){Icon(Icons.Default.ArrowBack,null,tint=gold,modifier=Modifier.clickable{back()});Spacer(Modifier.width(12.dp));Column(Modifier.weight(1f)){Text(s.name,color=Color.White,fontSize=20.sp,fontWeight=FontWeight.Bold);Text("سوره ${pn(s.number)} · ${pn(s.count)} آیه",color=gold,fontSize=12.sp)};Icon(Icons.Default.Settings,null,tint=gold,modifier=Modifier.clickable{settings()})}
 Row(Modifier.padding(horizontal=14.dp),verticalAlignment=Alignment.CenterVertically){Text("نمایش ترجمه",color=ink);Switch(show,onShow);Spacer(Modifier.weight(1f));Text(tr,color=green,fontSize=12.sp)}
 OutlinedTextField(q,{q=it},Modifier.fillMaxWidth().padding(horizontal=12.dp),placeholder={Text("جست‌وجو در آیات")},singleLine=true)
 when {loading->Box(Modifier.fillMaxSize(),contentAlignment=Alignment.Center){CircularProgressIndicator()};err!=null->Box(Modifier.fillMaxSize(),contentAlignment=Alignment.Center){Text("داده سوره بارگذاری نشد: $err",color=Color.Red)};else->LazyColumn(contentPadding=PaddingValues(12.dp),verticalArrangement=Arrangement.spacedBy(9.dp)){if(s.number!=1&&s.number!=9&&q.isBlank())item{Text("بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",Modifier.fillMaxWidth().padding(12.dp),color=green,fontSize=23.sp,textAlign=TextAlign.Center)};items(verses.filter{q.isBlank()||it.arabic.contains(q)||it.translation.contains(q)||pn(it.number)==q||it.number.toString()==q}){v->val key="${s.number}:${v.number}";Card(shape=RoundedCornerShape(14.dp)){Column(Modifier.padding(15.dp)){Row(verticalAlignment=Alignment.CenterVertically){Text(pn(v.number),color=green);Spacer(Modifier.weight(1f));Text(if(key in marks)"★" else "☆",Modifier.clickable{toggle(key)},color=gold,fontSize=24.sp)};Text(v.arabic,Modifier.fillMaxWidth().padding(vertical=12.dp),color=ink,fontSize=25.sp,textAlign=TextAlign.Right,lineHeight=44.sp);if(show){HorizontalDivider(color=gold.copy(alpha=.4f));Text(v.translation,Modifier.fillMaxWidth().padding(top=10.dp),color=Color.DarkGray,fontSize=15.sp,textAlign=TextAlign.Right,lineHeight=27.sp)}}}}} }
 }
}
@Composable private fun Top(title:String,back:()->Unit){Row(Modifier.fillMaxWidth().background(forest).padding(16.dp),verticalAlignment=Alignment.CenterVertically){Icon(Icons.Default.ArrowBack,null,tint=gold,modifier=Modifier.clickable{back()});Spacer(Modifier.width(12.dp));Text(title,color=Color.White,fontSize=20.sp,fontWeight=FontWeight.Bold)}}
