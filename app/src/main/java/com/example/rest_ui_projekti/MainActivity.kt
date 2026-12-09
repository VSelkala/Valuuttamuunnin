
package com.example.rest_ui_projekti

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt


class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme(
                colorScheme = lightColorScheme(
                    primary = Color(0xFF24558A),
                    onPrimary = Color.White,
                    background = Color(0xFFF1F5F9),
                    surface = Color.White,
                    onSurface = Color(0xFF172D4F),
                    onSurfaceVariant = Color(0xFF64748B),
                    error = Color(0xFFB91C1C)
                )
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MainScreen()
                }
            }
        }
    }
}

data class CurrencyOption(
    val code: String,
    val name: String
)

@Composable
fun MainScreen() {

    var selectedPage by rememberSaveable {
        mutableStateOf(0)
    }

    var rates by remember {
        mutableStateOf<List<ExchangeRateInfo>>(emptyList())
    }

    var loading by remember {
        mutableStateOf(true)
    }

    // Haetaan valuutat sovelluksen käynnistyessä
    LaunchedEffect(Unit) {
        try {
            rates = RetrofitInstance.fetchRates()
        } catch (e: Exception) {
            android.util.Log.e("VALUUTTA_API", "Valuuttojen haku epäonnistui", e)
        } finally {
            loading = false
        }
    }

    // Muodostetaan valittavien valuuttojen lista
    val currencyOptions = remember(rates) {
        listOf(CurrencyOption("EUR", "Euro")) +
                rates
                    .filter { it.currency != "EUR" }
                    .sortedBy { it.currency }
                    .map {
                        CurrencyOption(
                            it.currency,
                            it.currencyNameFi ?: it.currencyNameEn ?: it.currency
                        )
                    }
    }

    Scaffold(
        bottomBar = {
            NavigationBar {

                NavigationBarItem(
                    selected = selectedPage == 0,
                    onClick = { selectedPage = 0 },
                    icon = {
                        Text("€")
                    },
                    label = {
                        Text("Valuuttamuunnin")
                    }
                )

                NavigationBarItem(
                    selected = selectedPage == 1,
                    onClick = { selectedPage = 1 },
                    icon = {
                        Text("↗")
                    },
                    label = {
                        Text("Kurssikehitys")
                    }
                )
            }
        }
    ) { innerPadding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedPage) {

                0 -> CurrencyScreen(rates, currencyOptions, loading)

                1 -> HistoricalRatesScreen(currencyOptions)
            }
        }
    }
}
@Composable
fun CurrencyScreen(
    rates: List<ExchangeRateInfo>,
    currencyOptions: List<CurrencyOption>,
    loading: Boolean
) {


    var baseCurrency by rememberSaveable {
        mutableStateOf("EUR")
    }

    var quoteCurrency by rememberSaveable {
        mutableStateOf("USD")
    }

    var result by remember {
        mutableStateOf<RateResult?>(null)
    }

    var error by remember {
        mutableStateOf<String?>(null)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = "Valuuttakurssit",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Tarkista valuuttojen ajantasaiset viitekurssit",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.height(36.dp))

        CurrencyDropdown(
            label = "Lähtövaluutta",
            selected = baseCurrency,
            options = currencyOptions,
            onSelect = {
                baseCurrency = it
                result = null
            }
        )

        Spacer(modifier = Modifier.height(20.dp))

        CurrencyDropdown(
            label = "Kohdevaluutta",
            selected = quoteCurrency,
            options = currencyOptions,
            onSelect = {
                quoteCurrency = it
                result = null
            }
        )

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = {
                error = null
                result = null

                if (rates.isEmpty()) {
                    error = "Valuuttakursseja ei ole vielä ladattu."
                } else {
                    result = calculateRate(
                        rates = rates,
                        base = baseCurrency,
                        quote = quoteCurrency
                    )

                    if (result == null) {
                        error = "Valituille valuutoille ei löytynyt yhteistä kurssipäivää."
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            enabled = !loading,
            shape = RoundedCornerShape(14.dp),
            contentPadding = PaddingValues(16.dp)
        ) {
            Text(
                "Hae vaihtokurssi",
                style = MaterialTheme.typography.titleMedium
                )
        }

        Spacer(modifier = Modifier.height(32.dp))

        if (loading) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CircularProgressIndicator(
                    color = MaterialTheme.colorScheme.primary,
                    strokeWidth = 3.dp
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Haetaan valuuttakursseja...",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        result?.let {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 2.dp
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "VAIHTOKURSSI",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = String.format(
                            Locale.getDefault(),
                            "1 %s = %.6f %s",
                            baseCurrency,
                            it.value,
                            quoteCurrency
                        ),
                        fontSize = 24.sp,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    HorizontalDivider()

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Kurssipäivä: ${it.date}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        error?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}

@Composable
fun HistoricalRatesScreen(
    currencyOptions: List<CurrencyOption>
) {

    var selectedCurrency by rememberSaveable {
        mutableStateOf("USD")
    }

    var selectedYears by rememberSaveable {
        mutableIntStateOf(1)
    }

    var historicalRates by remember {
        mutableStateOf<List<ExchangeRateInfo>>(emptyList())
    }

    var error by remember {
        mutableStateOf<String?>(null)
    }

    var loading by remember {
        mutableStateOf(false)
    }

    val scope = rememberCoroutineScope()


    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.Start
    ) {

        Text(
            text = "Kurssikehitys",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Tarkastele valuuttakurssien kehitystä suhteessa Euroon",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(32.dp))

        CurrencyDropdown(
            label = "Valuutta",
            selected = selectedCurrency,
            options = currencyOptions,
            onSelect = { selectedCurrency = it }
        )

        Spacer(modifier = Modifier.height(28.dp))

        Text(
            text = "Tarkastelujakso",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(12.dp))

        SingleChoiceSegmentedButtonRow(
            modifier = Modifier.fillMaxWidth()
        ) {
            listOf(1, 3, 10).forEachIndexed { index, years ->

                SegmentedButton(
                    selected = selectedYears == years,
                    onClick = { selectedYears = years },
                    shape = SegmentedButtonDefaults.itemShape(
                        index = index,
                        count = 3
                    )
                ) {
                    Text("$years v")
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        if (loading) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp)
            ) {
                CircularProgressIndicator()

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Haetaan historiallisia kursseja...",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Text(
                    text = "Pitkä aikaväli voi kestää hetken.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Button(
            onClick = {
                scope.launch {
                    loading = true
                    error = null
                    historicalRates = emptyList()

                    try {
                        historicalRates = RetrofitInstance.fetchHistoricalRates(
                            currency = selectedCurrency,
                            years = selectedYears.toLong()
                        )

                        android.util.Log.d(
                            "HISTORICAL_RATES",
                            "Haettu ${historicalRates.size} valuuttatietuetta"
                        )

                        historicalRates.forEach { rate ->
                            android.util.Log.d(
                                "HISTORICAL_RATES",
                                "${rate.currency}: ${rate.exchangeRates.size} havaintoa"
                            )
                        }

                    } catch (e: Exception) {
                        error = "Kurssien haku epäonnistui: ${e.localizedMessage}"

                        android.util.Log.e(
                            "HISTORICAL_RATES",
                            "Historiatiedon haku epäonnistui",
                            e
                        )

                    } finally {
                        loading = false
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(14.dp),
            enabled = !loading
        ) {
            Text(
                "Hae kurssikehitys",
                style = MaterialTheme.typography.titleMedium
            )
        }
        if (historicalRates.isNotEmpty() && !loading) {
            Spacer(modifier = Modifier.height(24.dp))

            val selectedRate = historicalRates.firstOrNull {
                it.currency == selectedCurrency
            }

            selectedRate?.let { rate ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = 2.dp
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        HistoricalRateChart(
                            observations = rate.exchangeRates,
                            currency = rate.currency
                        )
                    }
                }
            }
        }
    }
}


@Composable
fun HistoricalRateChart(
    observations: List<RateObservation>,
    currency: String
) {
    val formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy")

    val points: List<Pair<LocalDate, Double>> = remember(observations) {
        observations.mapNotNull { observation ->
            try {
                val date = LocalDate.parse(
                    observation.observationDate,
                    formatter
                )

                val value = observation.asDouble()

                if (value != null) {
                    Pair(date, value)
                } else {
                    null
                }
            } catch (e: Exception) {
                null
            }
        }.sortedBy { it.first }
    }

    if (points.size < 2) {
        Text("Kuvaajan piirtämiseen ei ole riittävästi tietoa.")
        return
    }

    val minValue: Double = points.minOf { it.second }
    val maxValue: Double = points.maxOf { it.second }
    val range = (maxValue - minValue).takeIf { it > 0.0 } ?: 1.0

    val lineColor = MaterialTheme.colorScheme.primary
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val surfaceColor = MaterialTheme.colorScheme.surface
    var selectedPointIndex by remember {
        mutableIntStateOf(-1)
    }

    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = "$currency – 1 EUR = ${
                String.format(Locale.US, "%.4f", points.last().second)
            } $currency",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(190.dp)
        ) {
            Column(
                modifier = Modifier
                    .width(65.dp)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                for (i in 0..4) {
                    val value = maxValue - (maxValue - minValue) * i / 4

                    Text(
                        text = String.format(Locale.US, "%.4f", value),
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }

            Canvas(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .pointerInput(points) {
                        detectTapGestures { offset ->
                            val leftPadding = 12.dp.toPx()
                            val rightPadding = 12.dp.toPx()

                            val chartWidth = size.width - leftPadding - rightPadding

                            val adjustedX = (offset.x - leftPadding)
                                .coerceIn(0f, chartWidth)

                            val index = (
                                    adjustedX / chartWidth * (points.size - 1)
                                    ).roundToInt().coerceIn(0, points.lastIndex)

                            selectedPointIndex = index
                        }
                    }
            ) {
                val leftPadding = 12.dp.toPx()
                val rightPadding = 12.dp.toPx()
                val topPadding = 12.dp.toPx()
                val bottomPadding = 12.dp.toPx()

                val chartWidth = size.width - leftPadding - rightPadding
                val chartHeight = size.height - topPadding - bottomPadding

                // Vaaka-akselin apuviivat
                for (i in 0..4) {
                    val y = topPadding + chartHeight * i / 4

                    drawLine(
                        color = gridColor,
                        start = Offset(leftPadding, y),
                        end = Offset(size.width - rightPadding, y),
                        strokeWidth = 1.dp.toPx()
                    )
                }

                // Kurssikäyrä
                val path = Path()

                points.forEachIndexed { index, point ->
                    val x = leftPadding +
                            chartWidth * index / (points.size - 1)

                    val y = topPadding +
                            chartHeight * (1.0 - (point.second - minValue) / range)

                    if (index == 0) {
                        path.moveTo(x, y.toFloat())
                    } else {
                        path.lineTo(x, y.toFloat())
                    }
                }

                drawPath(
                    path = path,
                    color = lineColor,
                    style = Stroke(
                        width = 3.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                )
                if (selectedPointIndex >= 0) {
                    val selectedPoint = points[selectedPointIndex]

                    val x = leftPadding +
                            chartWidth * selectedPointIndex / (points.size - 1)

                    val y = topPadding +
                            chartHeight * (1.0 - (selectedPoint.second - minValue) / range)

                    drawCircle(
                        color = lineColor,
                        radius = 7.dp.toPx(),
                        center = Offset(x, y.toFloat())
                    )

                    drawCircle(
                        color = surfaceColor,
                        radius = 3.dp.toPx(),
                        center = Offset(x, y.toFloat())
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 77.dp, end = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            val dateFormatter = DateTimeFormatter.ofPattern("MM/yy")

            val dateCount = 5

            for (i in 0 until dateCount) {
                val index = (
                        i * (points.size - 1) / (dateCount - 1)
                        )

                Text(
                    text = points[index].first.format(dateFormatter),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (selectedPointIndex >= 0) {
            val selectedPoint = points[selectedPointIndex]

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Valittu: ${
                    selectedPoint.first.format(formatter)
                }  |  ${
                    String.format(Locale.US, "%.4f", selectedPoint.second)
                } $currency",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
fun CurrencyDropdown(
    label: String,
    selected: String,
    options: List<CurrencyOption>,
    onSelect: (String) -> Unit
) {

    var expanded by remember {
        mutableStateOf(false)
    }

    val selectedOption = options.firstOrNull {
        it.code == selected
    }

    Column(
        modifier = Modifier.fillMaxWidth()
    ) {

        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(8.dp))

        Box {

            OutlinedCard(
                onClick = { expanded = true },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.outlinedCardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Text(
                        text = selected,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    Text(
                        text = selectedOption?.name ?: selected,
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.bodyLarge
                    )

                    Icon(
                        imageVector = Icons.Default.ArrowDropDown,
                        contentDescription = "Avaa valuuttalista"
                    )
                }
            }

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier
                    .fillMaxWidth(0.85f)
                    .heightIn(max = 350.dp)
            ) {
                options.forEach { option ->

                    DropdownMenuItem(
                        text = {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = option.code,
                                    color = MaterialTheme.colorScheme.primary,
                                    style = MaterialTheme.typography.titleSmall
                                )

                                Spacer(modifier = Modifier.width(12.dp))

                                Text(
                                    text = option.name,
                                    modifier = Modifier.weight(1f)
                                )

                                if (option.code == selected) {
                                    Text(
                                        text = "✓",
                                        color = MaterialTheme.colorScheme.primary,
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                }
                            }
                        },
                        onClick = {
                            onSelect(option.code)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}
