package app.platelog.ui

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private const val OFF = "https://world.openfoodfacts.org"

/** The user's Open Food Facts page: the account, and the products added from this phone. */
@Composable
fun FoodFactsScreen(s: UiState, vm: AppViewModel) {
    val p = LocalPalette.current
    val context = LocalContext.current
    val open = { url: String -> runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }; Unit }
    val user = s.offUser
    BackHandler { vm.open(Screen.Settings) }

    Column(Modifier.fillMaxSize().background(p.bg).safeDrawingPadding().imePadding()) {
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            TopBar("Open Food Facts") { vm.open(Screen.Settings) }
            if (user == null) SignInCard(vm, vm.contribute) else {
                ModeCard("👤", user, p.skyBg) {
                    val count = s.offSent.size
                    Text("$count ${if (count == 1) "product" else "products"} added from this phone", color = p.text, fontWeight = FontWeight.Bold)
                    GradientButton("📷 Scan a product to add") { vm.startAdd(autostart = "scan") }
                }
                Text("Added from this phone", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = p.text)
                if (s.offSent.isEmpty()) Text(
                    "Nothing yet. Scan a barcode that Open Food Facts does not know, then choose \"Add to Open Food Facts\".", color = p.muted,
                )
                s.offSent.forEach { item ->
                    Column(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(p.card)
                            .clickable(onClickLabel = "View on Open Food Facts") { open("$OFF/product/${item.code}") }.padding(14.dp),
                    ) {
                        Text(listOf(item.brand, item.name).filter { it.isNotBlank() }.joinToString(" "), color = p.text, fontWeight = FontWeight.Bold)
                        Text("${item.code} · ${item.date}", color = p.muted, fontSize = 13.sp)
                        Text("View on Open Food Facts", color = p.accent, fontSize = 13.sp)
                    }
                }
            }
            Text("Open Food Facts is a free, open database of food products. What you add is public and helps everyone who scans that barcode.",
                color = p.muted, fontSize = 13.sp)
        }
        // The underlined links stay pinned at the very bottom of the screen.
        if (user == null) BottomLinks("Create a free account" to { open(OFF_SIGNUP_URL) })
        else BottomLinks(
            // The contributions page is addressed by username; with an email sign-in, offer the account page instead.
            if ('@' in user) "My account on the website" to { open("$OFF/cgi/session.pl") }
            else "My contributions on the website" to { open("$OFF/contributor/${Uri.encode(user)}") },
            "Sign out" to { vm.signOutOff() },
        )
    }
}
