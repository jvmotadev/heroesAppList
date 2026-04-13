# HeroesList App - Guia Passo a Passo

## Sobre o Projeto

O HeroesList e um aplicativo Android do tipo **Master/Detail**:
- A tela **Master** exibe uma lista de herois usando `RecyclerView`
- A tela **Detail** mostra os detalhes do heroi selecionado (imagem, nome, empresa e super-poderes)

---

## Estrutura do Projeto

```
com.example.heroeslist/
├── Hero.kt                 # Modelo de dados do heroi
├── HeroesAdapter.kt        # Adapter que conecta os dados ao RecyclerView
├── MasterActivity.kt       # Tela principal com a lista de herois
└── DetailActivity.kt       # Tela de detalhes do heroi

res/layout/
├── activity_master.xml         # Layout da tela principal (contem o RecyclerView)
├── activity_detail.xml         # Layout da tela de detalhes
└── recycler_view_item.xml      # Layout de cada item (celula) da lista

res/drawable/
├── batman.jpg, hulk.jpg, flash.jpg, drstrange.jpg, superman.jpg, ironman.jpg
```

---

## Passo 1 - Entendendo o RecyclerView

O `RecyclerView` e o componente recomendado pelo Google para exibir listas no Android. Ele e mais eficiente que o antigo `ListView` porque **recicla as views**: so mantem em memoria os itens visiveis na tela.

Para funcionar, ele precisa de 3 coisas:
1. **Layout** - onde o RecyclerView sera exibido (`activity_master.xml`)
2. **Adapter** - conecta os dados ao layout de cada item (`HeroesAdapter.kt`)
3. **Dados** - a lista de informacoes a ser exibida (lista de objetos `Hero`)

---

## Passo 2 - Criar a classe de modelo (Hero.kt)

A classe `Hero` representa cada heroi da lista. Ela guarda as informacoes que serao exibidas.

```kotlin
class Hero(
    val heroImage: Int,       // ID da imagem no drawable (ex: R.drawable.batman)
    val heroName: String,     // Nome do heroi
    val heroCompany: String,  // Empresa (DC Comics ou Marvel)
    val heroPowers: List<String>  // Lista de super-poderes
) : Serializable
```

**Por que `Serializable`?**
Quando o usuario clica em um heroi, precisamos enviar esse objeto para outra tela (DetailActivity). O Android usa `Intent` para isso, e o objeto precisa ser `Serializable` para poder ser "empacotado" e enviado.

**Por que `heroImage` e `Int`?**
No Android, cada imagem na pasta `drawable` recebe um numero inteiro (ID) gerado automaticamente. Por exemplo, `R.drawable.batman` e um `Int` que aponta para o arquivo `batman.jpg`.

---

## Passo 3 - Criar o layout do item da lista (recycler_view_item.xml)

Cada celula da lista mostra: imagem do heroi a esquerda, nome em negrito e empresa abaixo.

```xml
<LinearLayout orientation="horizontal">

    <ImageView
        android:id="@+id/heroImage"
        android:layout_width="120dp"
        android:layout_height="120dp" />

    <LinearLayout orientation="vertical">

        <TextView
            android:id="@+id/heroName"
            android:textStyle="bold"
            android:textSize="20sp" />

        <TextView
            android:id="@+id/heroCompany"
            android:textSize="14sp" />

    </LinearLayout>

</LinearLayout>
```

**O que e `LinearLayout`?**
E um container que organiza elementos em linha (horizontal) ou coluna (vertical). Aqui usamos um horizontal (imagem + textos lado a lado) com um vertical dentro (nome em cima, empresa embaixo).

**O que e `android:id`?**
E o identificador unico de cada componente. Usamos esse ID no codigo Kotlin para buscar o componente e alterar seu conteudo em tempo de execucao.

---

## Passo 4 - Criar o layout da tela principal (activity_master.xml)

A tela principal contem apenas um `RecyclerView` centralizado com margem de 16dp em todos os lados.

```xml
<androidx.constraintlayout.widget.ConstraintLayout>

    <androidx.recyclerview.widget.RecyclerView
        android:id="@+id/heroesRV"
        android:layout_margin="16dp"
        app:layoutManager="androidx.recyclerview.widget.LinearLayoutManager"
        tools:listitem="@layout/recycler_view_item" />

</androidx.constraintlayout.widget.ConstraintLayout>
```

**O que e `ConstraintLayout`?**
E um layout flexivel que posiciona elementos usando "restricoes" (constraints) - voce define a que cada lado do componente esta ancorado.

**O que e `tools:listitem`?**
Serve apenas para pre-visualizacao no Android Studio. Mostra como a lista vai parecer no editor, mas nao afeta o app em execucao.

---

## Passo 5 - Criar o Adapter (HeroesAdapter.kt)

O Adapter e a peca central. Ele faz a ponte entre os dados (lista de herois) e a interface (RecyclerView). Vamos entender cada parte:

### 5.1 - Declaracao da classe

```kotlin
class HeroesAdapter(
    private val heroes: List<Hero>,          // lista de herois
    private val context: Context,            // contexto da Activity que chamou
    private val click: (Hero) -> Unit        // funcao lambda para tratar cliques
) : RecyclerView.Adapter<HeroesAdapter.HeroesViewHolder>()
```

**O que e `Context`?**
E uma referencia ao ambiente da aplicacao. O Adapter precisa dele para "inflar" (criar) os layouts dos itens.

**O que e `(Hero) -> Unit`?**
E uma funcao lambda - uma funcao anonima que recebe um `Hero` e nao retorna nada (`Unit` = `void`). Quando o usuario clicar em um heroi, essa funcao sera chamada, e quem define o que acontece e a `MasterActivity`.

### 5.2 - ViewHolder (inner class)

```kotlin
inner class HeroesViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
    val heroName = itemView.findViewById<TextView>(R.id.heroName)
    val heroCompany = itemView.findViewById<TextView>(R.id.heroCompany)
    val heroImage = itemView.findViewById<ImageView>(R.id.heroImage)

    fun bind(hero: Hero) {
        heroName.text = hero.heroName
        heroCompany.text = hero.heroCompany
        heroImage.setImageResource(hero.heroImage)
        itemView.setOnClickListener { click(hero) }
    }
}
```

**O que e ViewHolder?**
E um "porta-views". Ele guarda as referencias aos componentes de interface (TextView, ImageView) de cada celula da lista. Isso evita chamar `findViewById` repetidamente, melhorando a performance.

**O que e `bind()`?**
E a funcao que preenche a celula com os dados de um heroi especifico. Tambem configura o clique.

### 5.3 - Metodos obrigatorios

```kotlin
// Cria uma nova celula (infla o layout XML)
override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HeroesViewHolder {
    val view = LayoutInflater.from(context).inflate(
        R.layout.recycler_view_item, parent, false
    )
    return HeroesViewHolder(itemView = view)
}

// Preenche uma celula com os dados do heroi na posicao indicada
override fun onBindViewHolder(holder: HeroesViewHolder, position: Int) {
    holder.bind(hero = heroes[position])
}

// Retorna quantos itens a lista tem
override fun getItemCount(): Int {
    return heroes.size
}
```

**O que e "inflar" um layout?**
"Inflar" significa transformar um arquivo XML em objetos de interface reais na memoria. O `LayoutInflater` le o XML e cria os componentes (ImageView, TextView, etc).

---

## Passo 6 - Criar a MasterActivity (MasterActivity.kt)

A Activity principal configura o RecyclerView e define o que acontece ao clicar em um heroi.

### 6.1 - Configuracao do RecyclerView

```kotlin
class MasterActivity : AppCompatActivity() {

    private lateinit var recyclerViewHeroes: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_master)

        recyclerViewHeroes = findViewById(R.id.heroesRV)

        recyclerViewHeroes.adapter = HeroesAdapter(
            heroes = this.createHeroes(),
            context = this,
            click = {
                // Ao clicar, abre a tela de detalhes passando o heroi
                val intent = Intent(this, DetailActivity::class.java)
                intent.putExtra("hero", it)
                startActivity(intent)
            }
        )

        recyclerViewHeroes.layoutManager = LinearLayoutManager(this)
        recyclerViewHeroes.setHasFixedSize(true)
        recyclerViewHeroes.addItemDecoration(
            DividerItemDecoration(this, LinearLayoutManager.VERTICAL)
        )
    }
}
```

**O que e `lateinit`?**
Significa "vou inicializar depois". Como o RecyclerView so pode ser buscado depois de `setContentView`, nao podemos inicializa-lo na declaracao.

**O que e `LinearLayoutManager`?**
Define como os itens sao organizados. `LinearLayoutManager` = lista vertical (um item embaixo do outro). Existem outros como `GridLayoutManager` (grade).

**O que e `DividerItemDecoration`?**
Adiciona uma linha divisoria entre os itens da lista.

**O que e `setHasFixedSize(true)`?**
Otimizacao: informa ao RecyclerView que o tamanho da lista nao muda, permitindo calculos mais rapidos.

### 6.2 - Criacao da lista de herois

```kotlin
private fun createHeroes(): List<Hero> {
    return listOf(
        Hero(heroImage = R.drawable.batman, heroName = "Batman",
             heroCompany = "DC Comics",
             heroPowers = listOf("Inteligencia", "Artes Marciais", ...)),
        // ... demais herois
    )
}
```

Em um app real, esses dados viriam de um servidor (API/webservice) ou banco de dados local.

### 6.3 - Como funciona o clique (lambda)

Quando criamos o Adapter, passamos uma funcao lambda no parametro `click`:

```kotlin
click = {
    val intent = Intent(this, DetailActivity::class.java)
    intent.putExtra("hero", it)   // "it" e o heroi clicado
    startActivity(intent)
}
```

O fluxo completo do clique:
1. Usuario toca em um item da lista
2. O `itemView.setOnClickListener` dentro do ViewHolder e acionado
3. Ele chama `click(hero)` - a funcao lambda que foi passada no construtor
4. A lambda cria um `Intent` e abre a `DetailActivity`, enviando o heroi como extra

**O que e `Intent`?**
E o mecanismo do Android para navegar entre telas. Voce pode "empacotar" dados extras nele usando `putExtra`.

**O que e `it`?**
Em lambdas Kotlin com um unico parametro, `it` e o nome implicito desse parametro. Neste caso, `it` e o objeto `Hero` que foi clicado.

---

## Passo 7 - Criar a DetailActivity (DetailActivity.kt)

A tela de detalhes recebe o heroi via Intent e exibe suas informacoes.

```kotlin
class DetailActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail)

        // Recupera o heroi enviado pela MasterActivity
        val hero = intent.getSerializableExtra("hero") as Hero

        // Busca os componentes do layout
        val heroImage = findViewById<ImageView>(R.id.detailHeroImage)
        val heroName = findViewById<TextView>(R.id.detailHeroName)
        val heroCompany = findViewById<TextView>(R.id.detailHeroCompany)
        val heroPowers = findViewById<TextView>(R.id.detailHeroPowers)

        // Preenche com os dados do heroi
        heroImage.setImageResource(hero.heroImage)
        heroName.text = hero.heroName
        heroCompany.text = hero.heroCompany
        heroPowers.text = hero.heroPowers.joinToString("\n") { "- $it" }
    }
}
```

**O que e `getSerializableExtra("hero") as Hero`?**
Recupera o objeto que foi enviado via `putExtra("hero", it)` e converte de volta para o tipo `Hero`.

**O que e `joinToString`?**
Transforma uma lista em texto. Exemplo: `listOf("Voo", "Forca").joinToString("\n") { "- $it" }` resulta em:
```
- Voo
- Forca
```

---

## Passo 8 - Configurar o AndroidManifest.xml

O manifesto registra todas as Activities do app e define qual e a tela inicial.

```xml
<application ...>

    <!-- Tela principal (LAUNCHER = abre ao clicar no icone do app) -->
    <activity
        android:name=".MasterActivity"
        android:exported="true">
        <intent-filter>
            <action android:name="android.intent.action.MAIN" />
            <category android:name="android.intent.category.LAUNCHER" />
        </intent-filter>
    </activity>

    <!-- Tela de detalhes (aberta internamente, nao precisa de intent-filter) -->
    <activity
        android:name=".DetailActivity"
        android:exported="false" />

</application>
```

**O que e `exported`?**
`true` = outras apps podem abrir essa Activity. `false` = so o proprio app pode abri-la.

**O que e `intent-filter` com MAIN + LAUNCHER?**
Define que esta Activity e a tela inicial do app - a que abre quando o usuario toca no icone.

---

## Resumo do Fluxo Completo

```
1. Usuario abre o app
   └── Android inicia MasterActivity (definida como LAUNCHER)

2. MasterActivity.onCreate()
   ├── Carrega o layout activity_master.xml
   ├── Cria a lista de herois (createHeroes)
   ├── Cria o HeroesAdapter passando: lista, context e lambda de clique
   └── Configura RecyclerView com adapter, layout manager e divisores

3. RecyclerView exibe a lista
   ├── Chama onCreateViewHolder() para criar celulas visiveis
   └── Chama onBindViewHolder() para preencher cada celula com dados

4. Usuario clica em um heroi
   ├── setOnClickListener e acionado no ViewHolder
   ├── Lambda click(hero) e executada
   ├── Cria Intent com o heroi como extra
   └── startActivity abre DetailActivity

5. DetailActivity.onCreate()
   ├── Carrega o layout activity_detail.xml
   ├── Recupera o heroi via getSerializableExtra
   └── Preenche imagem, nome, empresa e poderes na tela
```

---

## Imagens dos Herois

As imagens devem estar na pasta `res/drawable/` com os seguintes nomes:
- `batman.jpg`
- `hulk.jpg`
- `flash.jpg`
- `drstrange.jpg`
- `superman.jpg`
- `ironman.jpg`

Basta arrastar os arquivos de imagem para a pasta `drawable` no Android Studio.

---

## Para Replicar Este Projeto

1. Crie um novo projeto Android no Android Studio (Empty Views Activity)
2. Copie as imagens dos herois para `res/drawable/`
3. Crie os arquivos Kotlin: `Hero.kt`, `HeroesAdapter.kt`, `MasterActivity.kt`, `DetailActivity.kt`
4. Crie os layouts XML: `activity_master.xml`, `activity_detail.xml`, `recycler_view_item.xml`
5. Atualize o `AndroidManifest.xml` com as Activities
6. Remova a `MainActivity` padrao (classe + layout + entrada no manifesto)
7. Execute o app
