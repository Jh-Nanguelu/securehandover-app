package com.example.securehandover.features.product.presentation.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import coil.compose.AsyncImage
import com.example.securehandover.R
import com.example.securehandover.core.components.bars.GlobalBottomActionBar
import com.example.securehandover.core.components.headers.ScreenHeaderIndicator
import com.example.securehandover.core.components.scaffold.AppScaffold
import com.example.securehandover.core.ui.theme.*
import com.example.securehandover.features.product.presentation.components.PublicQuestionItem
import com.example.securehandover.features.product.presentation.components.QuestionData
import com.example.securehandover.features.product.presentation.components.SellerCard
import com.example.securehandover.features.product.presentation.viewmodel.ProductViewModel
import kotlinx.coroutines.launch

@Composable
fun ProductDetailScreen(
    listingId: String,
    viewModel: ProductViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {},
    onMakeOfferClick: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    val product = uiState.product

    var questionInput by remember { mutableStateOf("") }
    val replyInputs = remember { mutableStateMapOf<String, String>() }
    val scrollState = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()

    val resolvedLocation = remember(product) {
        val sellerZone = product?.seller?.locationZone?.trim().orEmpty()
        val listingZone = product?.locationZone?.trim().orEmpty()
        val candidates = listOf(sellerZone, listingZone).filter { it.isNotBlank() }

        candidates.firstOrNull { !it.equals("Roma Norte, CDMX", ignoreCase = true) }
            ?: candidates.firstOrNull()
            ?: "Ubicación aproximada"
    }

    val questions = remember(product) {
        product?.questions.orEmpty().map { question ->
            QuestionData(
                id = question.id,
                userNameAndTime = question.askerName,
                questionText = question.question,
                sellerNameTag = "${product?.seller?.visibleName ?: "Vendedor"} · Vendedor",
                sellerResponseText = question.answer
            )
        }
    }

    LaunchedEffect(listingId) {
        viewModel.loadProduct(listingId)
    }

    AppScaffold(
        showBackButton = true,
        onBackClick = onBackClick,
        bottomBar = {
            if (uiState.isOwner) {
                GlobalBottomActionBar(
                    infoText = "Esta publicación es tuya.",
                    buttonText = "Volver",
                    onButtonClick = onBackClick
                )
            } else {
                GlobalBottomActionBar(
                    infoText = "Verifica tu identidad antes de comprar o vender.",
                    buttonText = "Hacer una oferta",
                    onButtonClick = onMakeOfferClick
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ScreenHeaderIndicator(
                stepTitle = "02 / DETALLE DEL PRODUCTO",
                roleText = if (uiState.isOwner) "Vendedor" else "Comprador"
            )

            Text(
                text = product?.title ?: if (uiState.isLoading) "Cargando publicación..." else "Publicación",
                fontSize = 26.sp,
                fontWeight = FontWeight.Normal,
                color = PrimaryText,
                lineHeight = 30.sp
            )

            val images = product?.imageUrls.orEmpty()
            if (images.isNotEmpty()) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    itemsIndexed(images) { index, imageUrl ->
                        Box(
                            modifier = Modifier
                                .size(320.dp, 240.dp)
                                .clip(RoundedCornerShape(20.dp))
                        ) {
                            AsyncImage(
                                model = imageUrl,
                                contentDescription = product?.title,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )

                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(10.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color.White.copy(alpha = 0.92f))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "${index + 1} / ${images.size} fotos",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = PrimaryText
                                )
                            }
                        }
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(240.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xFFE2DDD7)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_camera),
                        contentDescription = null,
                        tint = SecondaryText.copy(alpha = 0.4f),
                        modifier = Modifier.size(64.dp)
                    )
                }
            }

            if (uiState.errorMessage != null) {
                Text(text = uiState.errorMessage.orEmpty(), color = RiskText, fontSize = 13.sp)
            }

            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = product?.let { "$${it.priceMxn.toInt()}" } ?: "—",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Normal,
                    color = PrimaryText
                )
                Text(
                    text = "MXN",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Normal,
                    color = SecondaryText,
                    modifier = Modifier.padding(bottom = 3.dp)
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!product?.condition.isNullOrBlank()) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Resume)
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = product?.condition.orEmpty(),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Normal,
                            color = SecondaryText
                        )
                    }
                }

                if (!product?.category.isNullOrBlank()) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Resume)
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = product?.category.orEmpty(),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Normal,
                            color = SecondaryText
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(ActionGreen.copy(alpha = 0.1f))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = resolvedLocation,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = ActionGreen
                    )
                }
            }

            Text(
                text = product?.description.orEmpty(),
                fontSize = 13.sp,
                fontWeight = FontWeight.Normal,
                color = SecondaryText,
                lineHeight = 18.sp
            )

            val seller = product?.seller
            val ratingText = if (
                seller != null &&
                seller.certifiedHandoversCount > 0 &&
                (seller.reputationRating ?: 0.0) > 0.0
            ) {
                "${"%.1f".format(seller.reputationRating)} / 5"
            } else {
                "Sin reseñas"
            }

            SellerCard(
                sellerInitials = seller?.visibleName?.take(2)?.uppercase().orEmpty(),
                sellerName = seller?.visibleName ?: "Vendedor",
                memberSinceAndLocation = resolvedLocation,
                rating = ratingText,
                certifiedDeliveriesCount = "${seller?.certifiedHandoversCount ?: 0} entregas certificadas",
                highlightsText = if (seller?.isIdentityVerified == true) {
                    "Identidad verificada por SecureHandover"
                } else {
                    "Vendedor registrado en SecureHandover"
                },
                isCertified = seller?.isIdentityVerified == true
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Preguntas públicas",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Normal,
                    color = PrimaryText
                )

                Text(
                    text = "${questions.size} preguntas",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Normal,
                    color = SecondaryText
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                questions.forEach { question ->
                    val isThisQuestionSending = uiState.answeringQuestionId == question.id
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        PublicQuestionItem(question = question)

                        if (uiState.isOwner && question.sellerResponseText.isNullOrBlank()) {
                            val currentReply = replyInputs[question.id].orEmpty()
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(46.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.White)
                                    .border(
                                        BorderStroke(1.dp, ActionGreen.copy(alpha = 0.45f)),
                                        RoundedCornerShape(12.dp)
                                    )
                                    .padding(horizontal = 12.dp),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    BasicTextField(
                                        value = currentReply,
                                        onValueChange = {
                                            replyInputs[question.id] = it
                                            if (uiState.questionError != null) viewModel.clearQuestionError()
                                        },
                                        enabled = !isThisQuestionSending,
                                        textStyle = LocalTextStyle.current.copy(
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Normal,
                                            color = PrimaryText
                                        ),
                                        singleLine = true,
                                        modifier = Modifier.weight(1f),
                                        decorationBox = { innerTextField ->
                                            if (currentReply.isEmpty()) {
                                                Text(
                                                    text = "Escribe una respuesta como vendedor...",
                                                    fontSize = 12.sp,
                                                    color = SecondaryText
                                                )
                                            }
                                            innerTextField()
                                        }
                                    )

                                    if (isThisQuestionSending) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(16.dp),
                                            color = ActionGreen,
                                            strokeWidth = 2.dp
                                        )
                                    } else {
                                        Icon(
                                            painter = painterResource(id = R.drawable.ic_send),
                                            contentDescription = "Responder pregunta",
                                            tint = ActionGreen,
                                            modifier = Modifier
                                                .size(16.dp)
                                                .clickable {
                                                    if (currentReply.isNotBlank()) {
                                                        viewModel.answerQuestion(
                                                            questionId = question.id,
                                                            answer = currentReply
                                                        ) {
                                                            replyInputs.remove(question.id)
                                                        }
                                                    }
                                                }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (!uiState.isOwner) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(SurfaceColor)
                        .border(BorderStroke(1.dp, BorderColor), RoundedCornerShape(14.dp))
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        BasicTextField(
                            value = questionInput,
                            onValueChange = {
                                questionInput = it
                                if (uiState.questionError != null) viewModel.clearQuestionError()
                            },
                            enabled = !uiState.isAskingQuestion,
                            textStyle = LocalTextStyle.current.copy(
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Normal,
                                color = ActionGreen
                            ),
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            decorationBox = { innerTextField ->
                                if (questionInput.isEmpty()) {
                                    Text(
                                        text = "Pregunta algo que todos puedan ver",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Normal,
                                        color = SecondaryText
                                    )
                                }
                                innerTextField()
                            }
                        )

                        if (uiState.isAskingQuestion) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = ActionGreen,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_send),
                                contentDescription = "Enviar pregunta",
                                tint = ActionGreen,
                                modifier = Modifier
                                    .size(18.dp)
                                    .clickable {
                                        if (questionInput.isNotBlank()) {
                                            viewModel.askQuestion(listingId, questionInput) {
                                                questionInput = ""
                                                coroutineScope.launch {
                                                    scrollState.animateScrollTo(scrollState.maxValue)
                                                }
                                            }
                                        }
                                    }
                            )
                        }
                    }
                }
            }

            if (uiState.questionError != null) {
                Text(text = uiState.questionError.orEmpty(), color = RiskText, fontSize = 12.sp)
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}