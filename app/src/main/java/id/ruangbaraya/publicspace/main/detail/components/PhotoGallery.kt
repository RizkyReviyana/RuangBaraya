package id.ruangbaraya.publicspace.main.detail.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import id.ruangbaraya.publicspace.main.detail.model.Ulasan

@Composable
fun PhotoGallery(
    ulasanList: List<Ulasan>,
    onPhotoClick: (String) -> Unit
) {
    // PERUBAHAN: Ambil 4 URL foto pertama yang tidak null
    val photoUrls = ulasanList.mapNotNull { it.urlFotoUlasan }.take(4)

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        photoUrls.forEach { url ->
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(url)
                    .crossfade(true)
                    .build(),
                contentDescription = "Foto pratinjau",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .weight(1f)
                    .aspectRatio(1f)
                    .clip(MaterialTheme.shapes.small)
                    .clickable { onPhotoClick(url) }
            )
        }
    }
}