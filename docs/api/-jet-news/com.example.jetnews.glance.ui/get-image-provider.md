//[JetNews](../../index.md)/[com.example.jetnews.glance.ui](index.md)/[getImageProvider](get-image-provider.md)

# getImageProvider

[Android]\
suspend fun [getImageProvider](get-image-provider.md)(imageUrl: String, context: Context): Bitmap

Loads an image through the context's Coil image loader and returns its bitmap. The request must produce a BitmapDrawable; failed requests and non-bitmap results have no fallback.

#### Return

The bitmap from the loaded drawable, not a Glance ImageProvider.

#### Parameters

Android

| | |
|---|---|
| imageUrl | URL of the image to load. |
| context | Context used to create the request and obtain the image loader. |