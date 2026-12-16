//[JetNews](../../../../index.md)/[com.example.jetnews.ui.home](../../index.md)/[HomeUiState](../index.md)/[NoPosts](index.md)

# NoPosts

[Android]\
data class [NoPosts](index.md)(val isLoading: Boolean, val errorMessages: List&lt;[ErrorMessage](../../../com.example.jetnews.utils/-error-message/index.md)&gt;, val searchInput: String) : [HomeUiState](../index.md)

There are no posts to render.

This could either be because they are still loading or they failed to load, and we are waiting to reload them.

## Constructors

| | |
|---|---|
| [NoPosts](-no-posts.md) | [Android]<br>constructor(isLoading: Boolean, errorMessages: List&lt;[ErrorMessage](../../../com.example.jetnews.utils/-error-message/index.md)&gt;, searchInput: String)<br>Creates a state with no loaded feed. |

## Properties

| Name | Summary |
|---|---|
| [errorMessages](error-messages.md) | [Android]<br>open override val [errorMessages](error-messages.md): List&lt;[ErrorMessage](../../../com.example.jetnews.utils/-error-message/index.md)&gt;<br>Errors awaiting display and acknowledgement by the UI. |
| [isLoading](is-loading.md) | [Android]<br>open override val [isLoading](is-loading.md): Boolean<br>Whether a feed load is in progress. |
| [searchInput](search-input.md) | [Android]<br>open override val [searchInput](search-input.md): String<br>Current search field text. |