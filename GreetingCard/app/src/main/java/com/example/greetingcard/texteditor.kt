package com.example.greetingcard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material.icons.Icons
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalTextToolbar
import androidx.compose.ui.platform.TextToolbar
import androidx.compose.ui.platform.TextToolbarStatus
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import kotlinx.coroutines.launch

object EmptyTextToolbar : TextToolbar {
    override val status: TextToolbarStatus = TextToolbarStatus.Hidden
    override fun showMenu(
        rect: Rect,
        onCopyRequested: (() -> Unit)?,
        onPasteRequested: (() -> Unit)?,
        onCutRequested: (() -> Unit)?,
        onSelectAllRequested: (() -> Unit)?
    ) {}
    override fun hide() {}
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun texteditor(navController: NavController) {
    val context = LocalContext.current
    val dataStore = remember { TextEditorDataStore(context) }
    val scope = rememberCoroutineScope()

    var textFieldValue by remember { mutableStateOf(TextFieldValue()) }
    var fontSizeToApply by remember { mutableStateOf(16) }
    var isLoaded by remember { mutableStateOf(false) }

    val clipboardManager = LocalClipboardManager.current
    var showCustomToolbar by remember { mutableStateOf(false) }

    val savedText by dataStore.textFlow.collectAsState(initial = "")
    val savedStyles by dataStore.stylesFlow.collectAsState(initial = "")

    LaunchedEffect(savedText, savedStyles) {
        if (!isLoaded && savedText.isNotEmpty()) {
            val annotatedString = savedStyles.toStyledAnnotatedString(savedText)
            textFieldValue = TextFieldValue(annotatedString)
            isLoaded = true
        } else if (savedText.isEmpty()){
            textFieldValue = TextFieldValue()
        }
    }

    fun saveToDataStore() {
        scope.launch {
            dataStore.saveText(textFieldValue.text)
            dataStore.saveStyles(textFieldValue.annotatedString.stylesToString())
        }
    }

    fun applyStyle(fontWeight: FontWeight? = null, fontStyle: FontStyle? = null, fontSize: Int? = null) {
        val selection = textFieldValue.selection
        if (selection.collapsed) return

        val overlappingStyles = textFieldValue.annotatedString.spanStyles.filter {
            selection.start < it.end && selection.end > it.start
        }

        val newStyle = SpanStyle(
            fontWeight = if (fontWeight != null) {
                val isAlreadyBold = overlappingStyles.isNotEmpty() && overlappingStyles.all { it.item.fontWeight == FontWeight.Bold }
                if (isAlreadyBold) FontWeight.Normal else fontWeight
            } else null,

            fontStyle = if (fontStyle != null) {
                val isAlreadyItalic = overlappingStyles.isNotEmpty() && overlappingStyles.all { it.item.fontStyle == FontStyle.Italic }
                if (isAlreadyItalic) FontStyle.Normal else fontStyle
            } else null,

            fontSize = fontSize?.sp ?: TextUnit.Unspecified
        )

        val newAnnotatedString = buildAnnotatedString {
            append(textFieldValue.annotatedString)
            addStyle(newStyle, selection.start, selection.end)
        }
        textFieldValue = textFieldValue.copy(annotatedString = newAnnotatedString)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                        Text(
                            "Text Editor",
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            painter = painterResource(id = R.drawable.icon_arrowback),
                            contentDescription = "Back",
                            tint = Color.Black
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFFa38583)
                )
            )
        },
        containerColor = Color(0xFFd9d4c5)
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .imePadding()
        ) {
            Column(modifier = Modifier.fillMaxSize().padding(bottom = 0.dp)) {
                Box(modifier = Modifier.weight(1f)) {
                    CompositionLocalProvider(LocalTextToolbar provides EmptyTextToolbar) {
                        OutlinedTextField(
                            value = textFieldValue,
                            onValueChange = { newTextFieldValue ->
                                textFieldValue = newTextFieldValue.copy(
                                    annotatedString = buildAnnotatedString {
                                        append(newTextFieldValue.text)
                                        textFieldValue.annotatedString.spanStyles.forEach { styleRange ->
                                            if (styleRange.end <= newTextFieldValue.text.length) {
                                                addStyle(styleRange.item, styleRange.start, styleRange.end)
                                            }
                                        }
                                    }
                                )
                                showCustomToolbar = !newTextFieldValue.selection.collapsed
                            },
                            modifier = Modifier.fillMaxSize(),
                            label = { Text("Your Text") }
                        )
                    }

                    if (showCustomToolbar) {
                        CustomTextToolbar(
                            onCopy = {
                                clipboardManager.setText(textFieldValue.annotatedString.subSequence(textFieldValue.selection))
                                showCustomToolbar = false
                            },
                            onCut = {
                                clipboardManager.setText(textFieldValue.annotatedString.subSequence(textFieldValue.selection))
                                val newText = textFieldValue.text.removeRange(
                                    startIndex = textFieldValue.selection.start,
                                    endIndex = textFieldValue.selection.end
                                )
                                textFieldValue = textFieldValue.copy(
                                    text = newText,
                                    selection = TextRange(textFieldValue.selection.start)
                                )
                                showCustomToolbar = false
                            },
                            onPaste = {
                                val clipboardText = clipboardManager.getText()
                                if (clipboardText != null) {
                                    val newText = textFieldValue.text.replaceRange(
                                        startIndex = textFieldValue.selection.start,
                                        endIndex = textFieldValue.selection.end,
                                        replacement = clipboardText.text
                                    )
                                    val newSelectionStart = textFieldValue.selection.start + clipboardText.text.length
                                    textFieldValue = textFieldValue.copy(
                                        text = newText,
                                        selection = TextRange(newSelectionStart)
                                    )
                                    showCustomToolbar = false
                                }
                            },
                            onSelectAll = {
                                textFieldValue = textFieldValue.copy(selection = TextRange(0, textFieldValue.text.length))
                            }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp, start = 8.dp, end = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        modifier = Modifier.size(40.dp).weight(1f),
                        contentPadding = PaddingValues(0.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                        onClick = {
                            if (fontSizeToApply > 8) {
                                fontSizeToApply -= 2
                                applyStyle(fontSize = fontSizeToApply)
                            }
                        }) { Icon(
                        painter = painterResource(id = R.drawable.text_minus),
                        contentDescription = "Minus",
                        tint = Color.Black,
                        modifier = Modifier.size(30.dp)
                    ) }
                    //Text(" Size: $fontSizeToApply ", fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp))
                    Button(
                        modifier = Modifier.size(40.dp).weight(1f),
                        contentPadding = PaddingValues(0.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                        onClick = {
                            if (fontSizeToApply < 40) {
                                fontSizeToApply += 2
                                applyStyle(fontSize = fontSizeToApply)
                            }
                        }) { Icon(
                        painter = painterResource(id = R.drawable.text_plus),
                        contentDescription = "Plus",
                        tint = Color.Black,
                        modifier = Modifier.size(30.dp)
                    ) }

                    Button(
                        modifier = Modifier.height(40.dp).weight(1f),
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        onClick = { applyStyle(fontWeight = FontWeight.Bold) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent)
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.format_bold),
                            contentDescription = "Bold",
                            tint = Color.Black,
                            modifier = Modifier.size(36.dp)
                        )
                    }

                    Button(
                        modifier = Modifier.height(40.dp).weight(1f),
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        onClick = { applyStyle(fontStyle = FontStyle.Italic) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent)
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.format_italic),
                            contentDescription = "Italic",
                            tint = Color.Black,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Button(
                        modifier = Modifier.height(40.dp).weight(1f),
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        onClick = {
                            textFieldValue = TextFieldValue()
                            scope.launch {
                                dataStore.saveText("")
                                dataStore.saveStyles("")
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent)
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.new_icon),
                            contentDescription = "New",
                            tint = Color.Black,
                            modifier = Modifier.size(30.dp)
                        )
                    }

                    Button(
                        modifier = Modifier.height(40.dp).weight(1f),
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        onClick = { saveToDataStore() },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent)
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.save_icon),
                            contentDescription = "Save",
                            tint = Color.Black,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CustomTextToolbar(
    onCopy: () -> Unit,
    onCut: () -> Unit,
    onPaste: () -> Unit,
    onSelectAll: () -> Unit
) {
    Card(
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = Modifier.wrapContentSize(),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp)
        ) {
            IconButton(onClick = onCut) {
                Icon(
                    painter = painterResource(id = R.drawable.content_cut),
                    contentDescription = "Cut",
                    tint = Color.Black,
                )
            }
            IconButton(onClick = onCopy) {
                Icon(
                    painter = painterResource(id = R.drawable.content_copy),
                    contentDescription = "Copy",
                    tint = Color.Black,
                )
            }
            IconButton(onClick = onPaste) {
                Icon(
                    painter = painterResource(id = R.drawable.content_paste),
                    contentDescription = "Paste",
                    tint = Color.Black,
                )
            }
            IconButton(onClick = onSelectAll) {
                Icon(
                    painter = painterResource(id = R.drawable.select_all),
                    contentDescription = "Select All",
                    tint = Color.Black,
                )
            }
        }
    }
}