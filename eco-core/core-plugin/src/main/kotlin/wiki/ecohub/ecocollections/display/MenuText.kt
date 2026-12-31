package wiki.ecohub.ecocollections.display

/** Text for menu icons, as written in the config. Icons format it themselves, to keep fonts and hover text. */
class MenuText(
    val name: String,
    val lore: List<String>,
    val description: List<String> = emptyList()
)
