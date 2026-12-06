package br.com.investorpro

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModelProvider
import br.com.investorpro.data.*
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

private val Navy = Color(0xFF101B2D)
private val Green = Color(0xFF20C997)
private val Bg = Color(0xFFF3F6FA)
private val br = Locale("pt", "BR")
private fun money(v: Double) = NumberFormat.getCurrencyInstance(br).format(v)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val dao = AppDatabase.get(this).investmentDao()
        setContent { InvestorApp(dao) }
    }
}

class PortfolioViewModel(private val dao: InvestmentDao) : ViewModel() {
    val investments = dao.observeInvestments().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val dividends = dao.observeDividends().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    fun add(ticker: String, name: String, category: String, qty: Double, avg: Double, price: Double) {
        viewModelScope.launch { dao.insertInvestment(Investment(ticker=ticker.uppercase(), name=name, category=category, quantity=qty, averagePrice=avg, currentPrice=price)) }
    }
    fun addDividend(ticker: String, description: String, amount: Double, date: String) {
        viewModelScope.launch { dao.insertDividend(Dividend(ticker=ticker.uppercase(), description=description, amount=amount, paymentDate=date)) }
    }
    fun delete(item: Investment) { viewModelScope.launch { dao.deleteInvestment(item) } }
}

@Composable
fun InvestorApp(dao: InvestmentDao) {
    val vm: PortfolioViewModel = viewModel(factory = object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = PortfolioViewModel(dao) as T
    })
    val investments by vm.investments.collectAsState()
    val dividends by vm.dividends.collectAsState()
    var tab by remember { mutableStateOf(0) }
    var showAdd by remember { mutableStateOf(false) }
    var showDividend by remember { mutableStateOf(false) }
    val invested = investments.sumOf { it.invested }
    val market = investments.sumOf { it.marketValue }
    val result = market - invested
    MaterialTheme(colorScheme = lightColorScheme(primary = Navy, secondary = Green, background = Bg)) {
        Scaffold(
            containerColor = Bg,
            topBar = {
                Column(Modifier.fillMaxWidth().background(Navy).padding(horizontal=20.dp, vertical=18.dp)) {
                    Text("INVESTOR PRO", color=Color.White, fontSize=21.sp, fontWeight=FontWeight.Black)
                    Text("Seu patrimônio. Suas decisões. Seu futuro.", color=Color(0xFFB8C7D9), fontSize=11.sp)
                }
            },
            bottomBar = {
                NavigationBar(containerColor=Color.White) {
                    listOf("Resumo", "Carteira", "Proventos").forEachIndexed { i, label ->
                        NavigationBarItem(selected=tab==i, onClick={tab=i}, icon={Text(listOf("◫","▤","＄")[i])}, label={Text(label)})
                    }
                }
            },
            floatingActionButton = {
                if (tab == 1 || tab == 2) FloatingActionButton(onClick={ if(tab==1) showAdd=true else showDividend=true }, containerColor=Green, contentColor=Navy) { Text("+", fontSize=26.sp) }
            }
        ) { padding ->
            when(tab) {
                0 -> Dashboard(Modifier.padding(padding), invested, market, result, investments.size, dividends.sumOf { it.amount })
                1 -> Portfolio(Modifier.padding(padding), investments, vm)
                else -> Dividends(Modifier.padding(padding), dividends)
            }
        }
        if(showAdd) AddInvestmentDialog(onDismiss={showAdd=false}, onSave={t,n,c,q,a,p -> vm.add(t,n,c,q,a,p); showAdd=false})
        if(showDividend) AddDividendDialog(onDismiss={showDividend=false}, onSave={t,d,a,date -> vm.addDividend(t,d,a,date); showDividend=false})
    }
}

@Composable
fun Dashboard(modifier: Modifier, invested: Double, market: Double, result: Double, count: Int, dividends: Double) {
    LazyColumn(modifier.fillMaxSize().padding(16.dp), verticalArrangement=Arrangement.spacedBy(14.dp)) {
        item {
            Column(Modifier.fillMaxWidth().background(Navy, RoundedCornerShape(20.dp)).padding(20.dp)) {
                Text("PATRIMÔNIO ATUAL", color=Color(0xFFB8C7D9), fontSize=12.sp)
                Text(money(market), color=Color.White, fontSize=30.sp, fontWeight=FontWeight.Bold)
                Spacer(Modifier.height(14.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement=Arrangement.SpaceBetween) {
                    Metric("Total investido", money(invested), Color.White)
                    Metric("Resultado", money(result), if(result>=0) Green else Color(0xFFFF7B7B))
                }
            }
        }
        item {
            Row(horizontalArrangement=Arrangement.spacedBy(10.dp)) {
                SmallCard("Ativos", count.toString(), Modifier.weight(1f))
                SmallCard("Proventos registrados", money(dividends), Modifier.weight(1f))
            }
        }
        item { Text("Visão geral", fontSize=18.sp, fontWeight=FontWeight.Bold, color=Navy) }
        item {
            Card(colors=CardDefaults.cardColors(containerColor=Color.White), shape=RoundedCornerShape(16.dp)) {
                Column(Modifier.padding(16.dp), verticalArrangement=Arrangement.spacedBy(8.dp)) {
                    Text("Como interpretar", fontWeight=FontWeight.Bold)
                    Text("O resultado é a diferença entre o valor de mercado informado e o custo médio cadastrado. Atualize manualmente os preços até ativarmos uma fonte de cotações confiável.", color=Color.DarkGray, fontSize=13.sp)
                    Text("Próxima etapa: importação de notas e extratos para reduzir lançamentos manuais.", color=Navy, fontSize=13.sp, fontWeight=FontWeight.SemiBold)
                }
            }
        }
    }
}
@Composable fun Metric(label:String, value:String, color:Color) {
    Column { Text(label, color=Color(0xFFB8C7D9), fontSize=11.sp); Text(value, color=color, fontWeight=FontWeight.Bold, fontSize=16.sp) }
}
@Composable fun SmallCard(label:String, value:String, modifier:Modifier=Modifier) {
    Card(modifier, colors=CardDefaults.cardColors(containerColor=Color.White), shape=RoundedCornerShape(16.dp)) {
        Column(Modifier.padding(15.dp)) { Text(label, color=Color.Gray, fontSize=11.sp); Text(value, color=Navy, fontWeight=FontWeight.Bold, fontSize=17.sp) }
    }
}
@Composable
fun Portfolio(modifier: Modifier, items: List<Investment>, vm: PortfolioViewModel) {
    LazyColumn(modifier.fillMaxSize().padding(16.dp), verticalArrangement=Arrangement.spacedBy(10.dp)) {
        item { Text("Minha carteira", fontSize=22.sp, fontWeight=FontWeight.Bold, color=Navy); Text("Toque em um ativo para conferir os números.", color=Color.Gray, fontSize=12.sp) }
        if(items.isEmpty()) item { EmptyCard("Sua carteira está vazia", "Use o botão + para cadastrar seu primeiro ativo.") }
        items(items, key={it.id}) { item ->
            Card(colors=CardDefaults.cardColors(containerColor=Color.White), shape=RoundedCornerShape(16.dp)) {
                Column(Modifier.fillMaxWidth().padding(15.dp)) {
                    Row(verticalAlignment=Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(item.ticker, fontWeight=FontWeight.Bold, fontSize=18.sp, color=Navy)
                            Text("${item.name} • ${item.category}", color=Color.Gray, fontSize=12.sp)
                        }
                        Text(money(item.marketValue), fontWeight=FontWeight.Bold, color=Navy)
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement=Arrangement.SpaceBetween) {
                        Text("${item.quantity} cotas/ações", fontSize=12.sp, color=Color.Gray)
                        Text("PM ${money(item.averagePrice)}", fontSize=12.sp, color=Color.Gray)
                        Text("${if(item.result>=0) "+" else ""}${money(item.result)} (${String.format(br,"%.2f",item.resultPercent)}%)", fontSize=12.sp, color=if(item.result>=0) Color(0xFF138A62) else Color.Red)
                    }
                    TextButton(onClick={vm.delete(item)}) { Text("Excluir ativo", color=Color(0xFFB04444)) }
                }
            }
        }
    }
}
@Composable
fun Dividends(modifier: Modifier, items: List<Dividend>) {
    LazyColumn(modifier.fillMaxSize().padding(16.dp), verticalArrangement=Arrangement.spacedBy(10.dp)) {
        item { Text("Proventos", fontSize=22.sp, fontWeight=FontWeight.Bold, color=Navy); Text("Registre dividendos, JCP e rendimentos de FIIs.", color=Color.Gray, fontSize=12.sp) }
        if(items.isEmpty()) item { EmptyCard("Nenhum provento registrado", "Use + para adicionar um recebimento.") }
        items(items, key={it.id}) { d ->
            Card(colors=CardDefaults.cardColors(containerColor=Color.White)) {
                Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement=Arrangement.SpaceBetween, verticalAlignment=Alignment.CenterVertically) {
                    Column { Text(d.ticker, fontWeight=FontWeight.Bold, color=Navy); Text("${d.description} • ${d.paymentDate}", color=Color.Gray, fontSize=12.sp) }
                    Text(money(d.amount), color=Color(0xFF138A62), fontWeight=FontWeight.Bold)
                }
            }
        }
    }
}
@Composable fun EmptyCard(title:String, subtitle:String) {
    Card(colors=CardDefaults.cardColors(containerColor=Color.White)) {
        Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment=Alignment.CenterHorizontally) {
            Text("＋", fontSize=30.sp, color=Green); Text(title, fontWeight=FontWeight.Bold, color=Navy); Text(subtitle, color=Color.Gray, fontSize=12.sp)
        }
    }
}

@Composable
fun AddInvestmentDialog(onDismiss:()->Unit, onSave:(String,String,String,Double,Double,Double)->Unit) {
    var ticker by remember { mutableStateOf("") }; var name by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Ação") }; var qty by remember { mutableStateOf("") }
    var avg by remember { mutableStateOf("") }; var price by remember { mutableStateOf("") }
    AlertDialog(onDismissRequest=onDismiss, title={Text("Adicionar ativo")}, text={
        Column(verticalArrangement=Arrangement.spacedBy(8.dp)) {
            Field("Ticker (ex.: ITUB4)", ticker) { ticker=it.uppercase() }
            Field("Nome", name) { name=it }
            var expanded by remember { mutableStateOf(false) }
            Box {
                OutlinedButton(onClick={expanded=true}, modifier=Modifier.fillMaxWidth()) { Text("Categoria: $category") }
                DropdownMenu(expanded=expanded, onDismissRequest={expanded=false}) {
                    listOf("Ação","FII","ETF","BDR","Renda fixa","Tesouro Direto","Cripto").forEach { DropdownMenuItem(text={Text(it)}, onClick={category=it; expanded=false}) }
                }
            }
            Field("Quantidade", qty, true) { qty=it }
            Field("Preço médio (R$)", avg, true) { avg=it }
            Field("Preço atual (R$)", price, true) { price=it }
        }
    }, confirmButton={ TextButton(onClick={
        val q=qty.toDoubleOrNull(); val a=avg.toDoubleOrNull(); val p=price.toDoubleOrNull()
        if(ticker.isNotBlank() && name.isNotBlank() && q!=null && a!=null && p!=null && q>0 && a>=0 && p>=0) onSave(ticker,name,category,q,a,p)
    }) { Text("Salvar") } }, dismissButton={TextButton(onClick=onDismiss){Text("Cancelar")}})
}
@Composable
fun AddDividendDialog(onDismiss:()->Unit, onSave:(String,String,Double,String)->Unit) {
    var ticker by remember { mutableStateOf("") }; var desc by remember { mutableStateOf("Dividendo") }
    var amount by remember { mutableStateOf("") }; var date by remember { mutableStateOf("") }
    AlertDialog(onDismissRequest=onDismiss, title={Text("Registrar provento")}, text={
        Column(verticalArrangement=Arrangement.spacedBy(8.dp)) {
            Field("Ticker",ticker){ticker=it.uppercase()}
            Field("Tipo (dividendo, JCP, rendimento)",desc){desc=it}
            Field("Valor recebido (R$)",amount,true){amount=it}
            Field("Data (AAAA-MM-DD)",date){date=it}
        }
    }, confirmButton={TextButton(onClick={val v=amount.toDoubleOrNull(); if(ticker.isNotBlank() && v!=null && v>0 && date.isNotBlank()) onSave(ticker,desc,v,date)}){Text("Salvar")}},
        dismissButton={TextButton(onClick=onDismiss){Text("Cancelar")}})
}
@Composable
fun Field(label:String, value:String, numeric:Boolean=false, onChange:(String)->Unit) {
    OutlinedTextField(value=value, onValueChange=onChange, label={Text(label)}, singleLine=true, modifier=Modifier.fillMaxWidth(),
        keyboardOptions=KeyboardOptions(keyboardType=if(numeric) KeyboardType.Decimal else KeyboardType.Text))
}
