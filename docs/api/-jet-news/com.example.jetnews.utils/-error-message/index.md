//[JetNews](../../../index.md)/[com.example.jetnews.utils](../index.md)/[ErrorMessage](index.md)

# ErrorMessage

[Android]\
data class [ErrorMessage](index.md)(val id: Long, @StringResval messageId: Int)

A pending user-facing error identified separately from its localized message resource.

## Constructors

| | |
|---|---|
| [ErrorMessage](-error-message.md) | [Android]<br>constructor(id: Long, @StringResmessageId: Int)<br>Creates an error entry using a caller-supplied identifier and string resource. |

## Properties

| Name | Summary |
|---|---|
| [id](id.md) | [Android]<br>val [id](id.md): Long<br>Identifier used to track and dismiss this error occurrence. |
| [messageId](message-id.md) | [Android]<br>@StringRes<br>val [messageId](message-id.md): Int<br>Android string resource to resolve when displaying the error. |