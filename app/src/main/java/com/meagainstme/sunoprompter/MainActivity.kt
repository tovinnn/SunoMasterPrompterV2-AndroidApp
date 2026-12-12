package com.meagainstme.sunoprompter

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class GenrePreset(
    val id: String,
    val title: String,
    val style: String,
    val exclude: String,
    val sliders: String
)

object SunoEngine {
    val presets = listOf(
        GenrePreset(
            id = "pain",
            title = "Southern Melodic Pain Rap (138 BPM)",
            style = "Southern melodic pain rap, emotional minor-key grand piano, warm analog bass, crisp trap hi-hats, heavy 808 glides, soulful raspy male tenor, raw strained vocal runs, intimate room reverb, 138 bpm",
            exclude = "pop, EDM, rock, acoustic folk, cheerful, upbeat, robotic vocoder, thin mix, mumble, lo-fi crackle",
            sliders = "Weirdness/Variety: 8% (Locks vocal tag adherence)\nStyle Influence: 85%\nPivot A (Rawer): Swap 'intimate room reverb' -> 'dry upfront studio vocal, gospel organ swell'\nPivot B (Heavier): Add 'distorted sub-808, half-time snare'\nPivot C (Stripped): Replace drums with 'solo felt piano, cello drone'"
        ),
        GenrePreset(
            id = "trapsoul",
            title = "Dark Southern Trap Soul (94 BPM)",
            style = "Dark Southern trap soul, moody Rhodes electric piano, pitched vocal chops, deep sub-bass, sharp rimshots, silky falsetto mixed with gritty melodic cadence, late-night atmospheric stereo width, 94 bpm",
            exclude = "country, metal, bright synth-pop, harsh screamo, boom-bap, off-key, dry mono",
            sliders = "Weirdness/Variety: 10%\nStyle Influence: 80%\nPivot A (Smooth): Add 'lush background harmonies, fender bass'\nPivot B (Gritty): Add 'raspy chest-voice delivery, vinyl warmth'\nPivot C (Slowed): Drop tempo to '78 bpm, chopped and screwed vocal pitch'"
        ),
        GenrePreset(
            id = "dallas",
            title = "Dallas Late-Night R&B / Bounce (102 BPM)",
            style = "Dallas Texas R&B bounce, warm 90s-inspired synth pads, crisp snap percussion, deep round 808 kick, agile melodic male vocals, layered tight harmonies, clean modern master, 102 bpm",
            exclude = "rock, heavy metal, polka, opera, harsh distortion, hyperpop, flat dynamics",
            sliders = "Weirdness/Variety: 6%\nStyle Influence: 88%\nPivot A (Club): Add 'sub-heavy trunk bass, energetic ad-libs'\nPivot B (Intimate): Add 'acoustic guitar fingerpicking, whisper harmonies'\nPivot C (Throwback): Add 'talkbox accents, G-funk whistle lead'"
        ),
        GenrePreset(
            id = "choppa",
            title = "Aggressive LA / AR Street Rap (152 BPM)",
            style = "Aggressive Southern street rap, dark orchestral brass stabs, eerie bell melody, rattling triple-time hi-hats, punching 808s, urgent gravelly delivery, tight double-tracked punches, 152 bpm",
            exclude = "ballad, acoustic, jazz, soft, auto-tune crooning, ambient, slow tempo",
            sliders = "Weirdness/Variety: 5%\nStyle Influence: 90%\nPivot A (Menacing): Add 'haunting choir pad, detuned piano'\nPivot B (Bouncy): Add 'New Orleans bounce snare pattern, brass horn hits'\nPivot C (Minimal): Strip to '808 bassline and clap only'"
        ),
        GenrePreset(
            id = "stadium",
            title = "Anthemic Auto-Croon & Choir Ballad (84 BPM)",
            style = "Anthemic emotional rap ballad, soaring gospel choir backing, cinematic strings, thunderous halftime drums, passionate belting male vocals with subtle pitch-correction sheen, wide arena mix, 84 bpm",
            exclude = "comedy, punk, techno, minimal, dry vocals, tinny percussion",
            sliders = "Weirdness/Variety: 12%\nStyle Influence: 82%\nPivot A (Church): Add 'Hammond B3 organ, handclaps'\nPivot B (Modern): Add 'cinematic sub-drops, reverse synth risers'\nPivot C (Acoustic): Strip to 'grand piano and string quartet'"
        )
    )

    private val dnaMap = mapOf(
        "rod wave" to "soulful husky baritone-tenor, gospel-inflected vocal cracks, deeply emotional pain-rap phrasing",
        "lil wayne" to "raspy nasal cadence, razor-sharp multi-syllabic punchlines, agile rhythmic pocket shifts, gravelly ad-libs",
        "yungeen ace" to "melodic pain-soaked tenor, urgent vibrato, raw storytelling cadence",
        "lil poppa" to "laid-back introspective Southern drawl, melancholic melodic flow, understated pain delivery",
        "nba youngboy" to "high-energy raw Louisiana vocal grit, passionate strained phrasing, relentless rhythmic cadence",
        "mo3" to "powerful Texas blues-rap belting, soulful raspy runs, raw street-gospel delivery",
        "finesse2tymes" to "deep authoritative Memphis baritone, calm conversational pocket, heavy-hitting cadence",
        "kehlani" to "silky agile R&B soprano, stacked lush harmonies, sultry rhythmic phrasing",
        "chris brown" to "versatile athletic R&B tenor, crisp falsetto flips, tight rhythmic vocal percussion",
        "kevin gates" to "commanding resonant Southern baritone, melodic cadence switches, intense emotional inflection"
    )

    fun translateDna(raw: String): String {
        if (raw.isBlank()) return ""
        return raw.lowercase()
            .split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .joinToString(", ") { token ->
                dnaMap[token] ?: "inspired by ${token.replace(Regex("[^a-z0-9 ]"), "")} vocal texture and cadence"
            }
    }

    fun formatLyrics(raw: String): String {
        if (raw.isBlank()) {
            return "[Intro]\n(Atmospheric piano & 808 swell)\n\n[Verse 1]\n[Melodic Cadence, Raw Vocal]\nEnter bars above to auto-format meta-tags..."
        }
        val blocks = raw.trim().split(Regex("\n\\s*\n"))
        val tags = listOf(
            "[Verse 1]\n[Melodic Cadence, Upfront Vocal]",
            "[Chorus]\n[Anthemic, Layered Harmonies, Full 808s]",
            "[Verse 2]\n[Faster Pocket, Crisp Ad-libs]",
            "[Bridge]\n[Stripped Instrumentation, Falsetto Run]",
            "[Outro]\n[Fade Out, Instrumental Echo]"
        )
        return blocks.mapIndexed { index, block ->
            val header = tags.getOrElse(index) { "[Verse ${index + 1}]" }
            val lines = block.lines().joinToString("\n") { it.trim() }
            "$header\n$lines"
        }.joinToString("\n\n")
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val darkColors = darkColorScheme(
                primary = Color(0xFFFF3E6C),
                background = Color(0xFF0D0D12),
                surface = Color(0xFF16161F),
                onPrimary = Color.White,
                onBackground = Color(0xFFF0F0F5),
                onSurface = Color(0xFFF0F0F5),
                outline = Color(0xFF2A2A38)
            )
            MaterialTheme(colorScheme = darkColors) {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    SunoPrompterScreen()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SunoPrompterScreen() {
    val context = LocalContext.current
    var selectedPreset by remember { mutableStateOf(SunoEngine.presets.first()) }
    var dropdownExpanded by remember { mutableStateOf(false) }
    var dnaInput by remember { mutableStateOf("") }
    var lyricsInput by remember { mutableStateOf("") }

    val translatedDna = remember(dnaInput) { SunoEngine.translateDna(dnaInput) }
    val finalStyle = remember(selectedPreset, translatedDna) {
        if (translatedDna.isNotEmpty()) "${selectedPreset.style}, $translatedDna" else selectedPreset.style
    }
    val finalLyrics = remember(lyricsInput) { SunoEngine.formatLyrics(lyricsInput) }

    fun copyBlock(label: String, content: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText(label, content))
        Toast.makeText(context, "$label copied", Toast.LENGTH_SHORT).show()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.GraphicEq,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(26.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "SUNO v6 MASTER PROMPTER",
                color = MaterialTheme.colorScheme.primary,
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.8.sp
            )
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("1. GENRE & VOCAL PRESET", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF8E8EA0))

                ExposedDropdownMenuBox(
                    expanded = dropdownExpanded,
                    onExpandedChange = { dropdownExpanded = !dropdownExpanded }
                ) {
                    OutlinedTextField(
                        value = selectedPreset.title,
                        onValueChange = {},
                        readOnly = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = dropdownExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = dropdownExpanded,
                        onDismissRequest = { dropdownExpanded = false }
                    ) {
                        SunoEngine.presets.forEach { preset ->
                            DropdownMenuItem(
                                text = { Text(preset.title) },
                                onClick = {
                                    selectedPreset = preset
                                    dropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                Text("2. ARTIST-DNA REFERENCE (AUTO-TRANSLATED)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF8E8EA0))
                OutlinedTextField(
                    value = dnaInput,
                    onValueChange = { dnaInput = it },
                    placeholder = { Text("e.g. Rod Wave, Lil Wayne, Yungeen Ace, Kehlani") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("3. RAW LYRICS / HOOK IDEA", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF8E8EA0))
                OutlinedTextField(
                    value = lyricsInput,
                    onValueChange = { lyricsInput = it },
                    placeholder = { Text("Paste bars here. Separate Verse / Chorus with a blank line...") },
                    minLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedButton(
                    onClick = {
                        dnaInput = ""
                        lyricsInput = ""
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.DeleteSweep, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("CLEAR INPUTS")
                }
            }
        }

        OutputBlockCard("BLOCK 1: STYLE OF MUSIC", finalStyle) { copyBlock("Style of Music", finalStyle) }
        OutputBlockCard("BLOCK 2: EXCLUDE STYLES", selectedPreset.exclude) { copyBlock("Exclude Styles", selectedPreset.exclude) }
        OutputBlockCard("BLOCK 3: VARIETY & SLIDER PIVOTS", selectedPreset.sliders) { copyBlock("Slider Settings", selectedPreset.sliders) }
        OutputBlockCard("BLOCK 4: STRUCTURED LYRICS", finalLyrics) { copyBlock("Structured Lyrics", finalLyrics) }
    }
}

@Composable
fun OutputBlockCard(title: String, content: String, onCopy: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(title, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF8E8EA0))
                FilledTonalButton(
                    onClick = onCopy,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    modifier = Modifier.height(30.dp)
                ) {
                    Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("COPY", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF0A0A0E), RoundedCornerShape(8.dp))
                    .padding(10.dp)
            ) {
                Text(
                    text = content,
                    fontSize = 13.sp,
                    fontFamily = FontFamily.Monospace,
                    color = Color(0xFFF0F0F5),
                    lineHeight = 19.sp
                )
            }
        }
    }
}
