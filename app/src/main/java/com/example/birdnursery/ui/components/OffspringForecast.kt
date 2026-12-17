package com.example.birdnursery.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.birdnursery.data.model.Bird
import com.example.birdnursery.data.model.GouldianGenetics
import com.example.birdnursery.theme.BrownDark
import com.example.birdnursery.theme.BrownMedium

/** Прогноз возможных окрасов птенцов по генотипам родителей. */
@Composable
fun OffspringForecast(
    mother: Bird,
    father: Bird,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val available = remember { GouldianImageCatalog.availableFiles(context.applicationContext) }
    val predictions = remember(mother, father) {
        GouldianGenetics.predictOffspring(
            fatherHead = father.headGenotype,
            fatherBreast = father.breastGenotype,
            fatherBody = father.bodyGenotype,
            motherHead = mother.headGenotype,
            motherBreast = mother.breastGenotype,
            motherBody = mother.bodyGenotype
        )
    }
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            "🧬 Возможные окрасы птенцов",
            fontWeight = FontWeight.Bold,
            color = BrownDark,
            fontSize = 15.sp
        )
        listOf(GouldianGenetics.Sex.MALE to "Самцы", GouldianGenetics.Sex.FEMALE to "Самки")
            .forEach { (sex, title) ->
                val rows = predictions.filter { it.sex == sex }
                Text(
                    title,
                    color = BrownMedium,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
                rows.take(10).forEach { prediction ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        GouldianAssetImage(
                            file = GouldianGenetics.imageFile(
                                prediction.head,
                                prediction.breast,
                                prediction.body,
                                prediction.sex,
                                available
                            ),
                            contentDescription = prediction.label,
                            modifier = Modifier.size(40.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            prediction.label,
                            modifier = Modifier.weight(1f),
                            color = BrownDark,
                            fontSize = 13.sp
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            GouldianGenetics.formatPercent(prediction.probability),
                            color = BrownMedium,
                            fontSize = 13.sp,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
                if (rows.size > 10) {
                    Text(
                        "и ещё ${rows.size - 10} вариантов",
                        color = BrownMedium,
                        fontSize = 12.sp
                    )
                }
            }
    }
}
