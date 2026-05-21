# Pokédex MKP — Projeto M2

> **Branch:** `feature/m2` — implementação completa dos requisitos do M2

Aplicativo Pokédex multiplataforma (Android e iOS) desenvolvido com **Kotlin Multiplatform** e **Compose Multiplatform**.

---

## 👥 Integrantes

| Nome |
|------|
| Kauã Ricardo Das Neves Hermenegildo |
| João Guilherme d'Avila |
| João Gabriel d'Avila |

---

## 📋 Requisitos M2 Atendidos

| Requisito | Implementação |
|-----------|---------------|
| **ViewModel + StateFlow** | `PokedexViewModel`, `PokemonDetailViewModel`, `TeamViewModel` com estados `Loading / Success / Error` |
| **Offline-First (Room KMP)** | Sincronização inicial com a PokeAPI; dados persistidos em banco Room local para uso sem internet |
| **Duas tabelas Room** | `pokemon_cache` (lista + tipos) e `favorite_pokemon` (time capturado) |
| **Paginação** | `LIMIT / OFFSET` via `PokemonCacheDao.getPage()`, carregamento automático ao rolar a lista |
| **Filtros SQL** | `WHERE name LIKE '%query%' AND types LIKE '%tipo%'` — busca por nome e filtro por tipo |
| **HTTP em tempo real** | Tela de detalhe sempre busca dados atuais da PokeAPI (`/pokemon/{id}`) |
| **Favoritos com localização** | Ao adicionar ao time, o usuário informa o local de captura; campo obrigatório persistido no banco |

---

## 🗺️ Telas

- **Home** — ponto de entrada com navegação para Pokédex e Meu Time
- **Pokédex** — grade paginada com busca por nome e filtro por tipo (18 tipos)
- **Detalhe** — informações completas do Pokémon + botão adicionar/remover do time
- **Meu Time** — lista de Pokémons capturados com local de captura e botão de remoção

---

## 🛠️ Tecnologias

| Tecnologia | Versão | Uso |
|------------|--------|-----|
| Kotlin Multiplatform | 2.3.21 | Código compartilhado Android/iOS |
| Compose Multiplatform | 1.10.3 | UI compartilhada |
| Room KMP | 2.8.4 | Banco de dados offline-first |
| Ktor | 3.0.0 | Cliente HTTP para a PokeAPI |
| kotlinx.serialization | — | Deserialização JSON |
| Navigation Compose | 2.9.2 | Navegação type-safe entre telas |

---

## 🚀 Como executar

### Android
1. Abra o projeto no **Android Studio Meerkat** (ou superior)
2. Aguarde o Gradle sync
3. Execute a configuração `composeApp` em um emulador ou dispositivo Android

### iOS
1. Abra a pasta `iosApp` no **Xcode**
2. Execute em um simulador ou dispositivo iOS

---

## 📁 Estrutura do Projeto

```
composeApp/src/
├── commonMain/
│   └── kotlin/com/example/pokedex_mkp/
│       ├── data/
│       │   ├── api/              # Ktor HTTP client + DTOs (List, Detail, Type)
│       │   │   └── dto/
│       │   ├── db/               # Room entities, DAOs e Database (expect/actual)
│       │   └── repository/       # PokemonRepository — offline-first + HTTP
│       ├── navigation/           # Rotas de navegação (@Serializable)
│       ├── ui/                   # Telas Compose (Home, Pokédex, Detalhe, Time)
│       ├── viewmodel/            # ViewModels com StateFlow
│       ├── App.kt                # Entry point + NavHost + Scaffold + TopAppBar
│       └── UiState.kt            # sealed class Loading / Success / Error
├── androidMain/
│   └── kotlin/com/example/pokedex_mkp/
│       ├── MainActivity.kt
│       └── data/db/              # PokemonDatabase.android.kt (Room + Context)
└── iosMain/
    └── kotlin/com/example/pokedex_mkp/
        ├── MainViewController.kt
        └── data/db/              # PokemonDatabase.ios.kt (NSFileManager)
```

---

## 🔄 Arquitetura Offline-First

```
App inicia
   │
   ▼
syncIfNeeded() ──── banco vazio? ──── SIM ──► GET /pokemon?limit=10000
   │                                          └─► salva nomes + IDs
   │                                          GET /type/{18 tipos}
   │                                          └─► atualiza tipos no banco
   │
   ▼
getPokemons() ──── SQL local ──── filtra por nome/tipo, pagina 20/vez
   │
   ▼
getPokemonDetail() ──── HTTP direto ──► atualiza tipos no cache
```

---

## 📡 Endpoints PokeAPI utilizados

| Endpoint | Uso |
|----------|-----|
| `GET /pokemon?limit=10000` | Lista completa (sync inicial) |
| `GET /type/{typeName}` | Pokémons de cada tipo (18 chamadas no sync) |
| `GET /pokemon/{id}` | Detalhe em tempo real (tela de detalhe) |
