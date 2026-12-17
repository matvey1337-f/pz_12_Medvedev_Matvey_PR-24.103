package com.example.pz_12_medvedev_matvey_pr_24103
import androidx.compose.runtime.saveable.rememberSaveable
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

data class Movie(
    val id: Int,
    val title: String,
    val year: Int,
    val rating: Double,
    val genre: String,
    val description: String
)

object MovieRepository {
    val movies = listOf(
        Movie(
            id = 1,
            title = "Начало",
            year = 2010,
            rating = 8.8,
            genre = "Фантастика",
            description = "Вор, проникающий в сны людей, получает задание внедрить идею в сознание другого человека."
        ),
        Movie(
            id = 2,
            title = "Интерстеллар",
            year = 2014,
            rating = 8.6,
            genre = "Фантастика",
            description = "Группа исследователей отправляется сквозь червоточину в поисках нового дома для человечества."
        ),
        Movie(
            id = 3,
            title = "Матрица",
            year = 1999,
            rating = 8.7,
            genre = "Боевик",
            description = "Хакер узнаёт, что реальность — это симуляция, и присоединяется к восстанию против машин."
        ),
        Movie(
            id = 4,
            title = "Побег из Шоушенка",
            year = 1994,
            rating = 9.3,
            genre = "Драма",
            description = "Банкир, осуждённый за преступление, которого не совершал, находит надежду и дружбу в тюрьме."
        ),
        Movie(
            id = 5,
            title = "Криминальное чтиво",
            year = 1994,
            rating = 8.9,
            genre = "Криминал",
            description = "Несколько переплетённых историй о гангстерах, боксёре и грабителях."
        ),
        Movie(
            id = 6,
            title = "Гладиатор",
            year = 2000,
            rating = 8.5,
            genre = "Исторический",
            description = "Римский генерал, преданный императором, становится гладиатором и ищет мести."
        )
    )

    private val _favorites = mutableStateListOf<Int>()
    val favorites: List<Int> get() = _favorites

    fun isFavorite(id: Int): Boolean = _favorites.contains(id)

    fun toggleFavorite(id: Int) {
        if (_favorites.contains(id)) {
            _favorites.remove(id)
        } else {
            _favorites.add(id)
        }
    }

    fun getById(id: Int): Movie? = movies.find { it.id == id }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                MovieAppNavHost()
            }
        }
    }
}

@Composable
fun MovieAppNavHost() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "home"
    ) {
        composable("home") {
            HomeScreen(
                onMovieClick = { movieId ->
                    navController.navigate("detail/$movieId")
                },
                onFavoritesClick = {
                    navController.navigate("favorites")
                }
            )
        }

        composable(
            route = "detail/{movieId}",
            arguments = listOf(navArgument("movieId") { type = NavType.IntType })
        ) { backStackEntry ->
            val movieId = backStackEntry.arguments?.getInt("movieId") ?: 0
            DetailScreen(
                movieId = movieId,
                onBack = { navController.popBackStack() }
            )
        }

        composable("favorites") {
            FavoritesScreen(
                onMovieClick = { movieId ->
                    navController.navigate("detail/$movieId")
                },
                onBack = { navController.popBackStack() }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onMovieClick: (Int) -> Unit,
    onFavoritesClick: () -> Unit
) {
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var sortMode by rememberSaveable { mutableIntStateOf(0) }
    var sortMenuExpanded by remember { mutableStateOf(false) }

    val sortTitles = listOf("По умолчанию", "По рейтингу", "По году", "По алфавиту")

    val filteredMovies = MovieRepository.movies
        .filter {
            it.title.contains(searchQuery, ignoreCase = true) ||
                    it.genre.contains(searchQuery, ignoreCase = true)
        }
        .let { list ->
            when (sortMode) {
                1 -> list.sortedByDescending { it.rating }
                2 -> list.sortedByDescending { it.year }
                3 -> list.sortedBy { it.title }
                else -> list
            }
        }

    val listState = rememberLazyListState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Каталог фильмов") },
                actions = {
                    // Кнопка сортировки
                    Box {
                        IconButton(onClick = { sortMenuExpanded = true }) {
                            Icon(
                                imageVector = Icons.Default.MoreVert,
                                contentDescription = "Сортировка"
                            )
                        }
                        DropdownMenu(
                            expanded = sortMenuExpanded,
                            onDismissRequest = { sortMenuExpanded = false }
                        ) {
                            sortTitles.forEachIndexed { index, title ->
                                DropdownMenuItem(
                                    text = { Text(title) },
                                    onClick = {
                                        sortMode = index
                                        sortMenuExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    // Кнопка перехода в избранное
                    IconButton(onClick = onFavoritesClick) {
                        Icon(
                            imageVector = Icons.Default.Favorite,
                            contentDescription = "Избранное"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 12.dp)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text("Поиск по названию или жанру") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            )

            Text(
                text = "Сортировка: ${sortTitles[sortMode]}",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            if (filteredMovies.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Фильмы не найдены")
                }
            } else {
                LazyColumn(
                    state = listState,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filteredMovies, key = { it.id }) { movie ->
                        MovieCard(
                            movie = movie,
                            isFavorite = MovieRepository.isFavorite(movie.id),
                            onClick = { onMovieClick(movie.id) },
                            onFavoriteClick = { MovieRepository.toggleFavorite(movie.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MovieCard(
    movie: Movie,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onFavoriteClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = movie.title,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${movie.year} • ${movie.genre} • ★ ${movie.rating}",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            IconButton(onClick = onFavoriteClick) {
                Icon(
                    imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    contentDescription = "Избранное",
                    tint = if (isFavorite) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    movieId: Int,
    onBack: () -> Unit
) {
    val movie = MovieRepository.getById(movieId)
    if (movie == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text("Фильм не найден")
        }
        return
    }

    val isFavorite = MovieRepository.isFavorite(movieId)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(movie.title) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Назад"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            Text(
                text = movie.title,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "${movie.year} • ${movie.genre} • ★ ${movie.rating}",
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = movie.description,
                fontSize = 16.sp
            )
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = { MovieRepository.toggleFavorite(movieId) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    if (isFavorite) "Убрать из избранного"
                    else "♥ В избранное"
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoritesScreen(
    onMovieClick: (Int) -> Unit,
    onBack: () -> Unit
) {
    val favoriteMovies = MovieRepository.movies.filter {
        MovieRepository.favorites.contains(it.id)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Избранное") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Назад"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        if (favoriteMovies.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text("В избранном пока пусто")
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(favoriteMovies, key = { it.id }) { movie ->
                    MovieCard(
                        movie = movie,
                        isFavorite = true,
                        onClick = { onMovieClick(movie.id) },
                        onFavoriteClick = { MovieRepository.toggleFavorite(movie.id) }
                    )
                }
            }
        }
    }
}