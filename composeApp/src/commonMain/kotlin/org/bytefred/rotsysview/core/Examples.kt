package org.bytefred.rotsysview.core

/** A source of a set: a paper ("Paper: ..."), OEIS or a data page ("Data: ..."), shown behind the "i". */
data class ExampleLink(val title: String, val url: String)

/**
 * A property an example can have, shown as a small tag and offered as a filter in the Examples
 * dialog (only positive properties: an obstruction is in its group, not tagged "not convex").
 */
enum class ExampleProperty(val label: String, val holds: (RotationSystem) -> Boolean) {
    CONVEX("convex", { it.isConvex }),
    H_CONVEX("h-convex", { it.isHConvex }),
    GENERALIZED_TWISTED("generalized twisted", { it.isGeneralizedTwisted }),
    CROSSING_MAXIMAL("crossing-maximal", { crossingMaximal(it.n, it.crossings().size) }),
    ;

    companion object {
        fun byLabel(label: String): ExampleProperty? = entries.firstOrNull { it.label == label }

        /** The properties [rs] has (none if it is not drawable). */
        fun of(rs: RotationSystem): Set<ExampleProperty> = if (!rs.isDrawable) emptySet() else entries.filter { it.holds(rs) }.toSet()
    }
}

/**
 * A group of bundled examples, named by the property its examples show or obstruct, never by their
 * source (in display order, as in the index). [id] is unique (the loader checks it).
 */
class ExampleGroup(
    val id: String,
    val title: String,
    /** What the property is, one or two sentences (behind the "i" of the header), or null. */
    val info: String?,
    /** The heading is not yet approved by Manfred (UI convention 7, doc/CHECK_NEEDED.md). */
    val checkNeeded: Boolean = false,
) {
    override fun toString() = id
}

/**
 * A family generated for any n in [minN]..[maxN] (rotsys-sat's formulas), listed first in the
 * Examples dialog, the most basic one first. Only Load generates ([generate]); choosing a family or
 * its n computes nothing.
 */
enum class ExampleFamily(
    val title: String,
    val description: String,
    val minN: Int,
    val maxN: Int,
    /** Its properties for every n (ExamplesTest checks them). */
    val properties: Set<ExampleProperty>,
    private val build: (Int) -> RotationSystem,
) {
    PERFECT_CONVEX(
        "Perfect convex C_n", "Vertex k sees the other vertices in increasing order.", 4, 20,
        setOf(ExampleProperty.CONVEX, ExampleProperty.H_CONVEX, ExampleProperty.CROSSING_MAXIMAL), RotationSystem::perfectConvex,
    ),
    PERFECT_TWISTED(
        "Perfect twisted T_n", "Vertex k sees 0..k-1 increasing, then n-1..k+1 decreasing.", 4, 18,
        setOf(ExampleProperty.GENERALIZED_TWISTED, ExampleProperty.CROSSING_MAXIMAL), RotationSystem::perfectTwisted,
    ),
    ;

    val link: ExampleLink get() = ExampleLink("Paper: Bergold, Scheucher: Investigating Simple Drawings of K_n using SAT", "https://arxiv.org/abs/2504.02650")
    val id: String get() = name.lowercase().replace('_', '-')

    /** The name of the member for [n] (the loaded name). */
    fun nameOf(n: Int): String = "$id-n$n"

    fun generate(n: Int): RotationSystem {
        generations++
        return build(n)
    }

    companion object {
        /** How often [generate] ran (the tests check that choosing in the dialog generates nothing). */
        internal var generations = 0
            private set

        /** The family with the given [id] (its link's `example`), or null. */
        fun byId(id: String): ExampleFamily? = entries.firstOrNull { it.id == id }
    }
}

/**
 * A bundled file of rotation systems (often just one), PoCoView's example format: a JSON object with
 * the metadata and `"rotation_systems"`, the list of rotation systems `[[1,2,3],[0,2,3],...]`
 * (0-based, one per line). The same object is RotSysView's saved JSON file, so Open reads it too.
 * Members are decoded on demand, so the 11556 drawings of K_7 cost nothing until one is shown. A
 * member of a list is named `<name> #<index + 1>`; the dialog shows the [label].
 */
class ExampleSet internal constructor(
    /** The file below `composeApp/examples/`. */
    val path: String,
    val name: String,
    val group: ExampleGroup,
    val n: Int,
    /** Short, understandable without the description (the tree shows it, with the [properties]). */
    val label: String,
    /** One short sentence, shown when the set is selected (may be empty). */
    val description: String,
    /** Expert detail behind the "i" (a bound, a section of the paper), or null. */
    val note: String?,
    /** The description is not yet approved by Manfred (UI convention 7, doc/CHECK_NEEDED.md). */
    val checkNeeded: Boolean,
    /** Its papers and data pages, shown behind the "i" (may be empty). */
    val links: List<ExampleLink>,
    /**
     * The properties of its single rotation system, stored in the file (`"properties"`, checked by
     * ExamplesTest), so showing and filtering computes nothing; null for a list (they differ).
     */
    val properties: Set<ExampleProperty>?,
    /** Where the data comes from, null if typed in. */
    val source: String?,
    private val members: List<Any?>,
) {
    private val decoded = HashMap<Int, RotationSystem>()

    /** How many members are decoded so far (the tests check that choosing one decodes nothing). */
    internal val decodedCount: Int get() = decoded.size

    /** Number of members. */
    val size: Int get() = members.size

    /** Member [index], decoded. */
    fun rotationSystem(index: Int): RotationSystem = decoded.getOrPut(index) {
        try {
            rotationSystemOfJson(members[index])
        } catch (e: InvalidRotationSystemException) {
            error("$path, rotation system ${index + 1}: ${e.message}")
        }
    }

    /** The stored text of member [index] (its JSON line). */
    fun text(index: Int): String = rotationSystem(index).toJson()

    fun memberName(index: Int): String = if (size == 1) name else "$name #${index + 1}"

    fun position(index: Int): String = "#${index + 1} of $size"

    /** Whether member [i] has all of [properties] (decodes and tests it: only on Load). */
    fun memberHas(i: Int, properties: Set<ExampleProperty>): Boolean =
        rotationSystem(i).let { rs -> rs.isDrawable && properties.all { it.holds(rs) } }

    /** The members with all of [properties] (about 1.7 s for the 11556 of n7-all on the JVM). */
    fun membersWith(properties: Set<ExampleProperty>): List<Int> = (0 until size).filter { memberHas(it, properties) }
}

/** A member of an [ExampleSet]. */
data class ExampleRef(val set: ExampleSet, val index: Int) {
    val name: String get() = set.memberName(index)

    fun rotationSystem(): RotationSystem = set.rotationSystem(index)
}

/**
 * The catalogue of bundled examples (`composeApp/examples/index.json`: `"groups"`, each with its
 * files) and the generated [ExampleFamily]s. Data provenance and the schema: `doc/DEVELOPMENT.md`.
 */
object Examples {
    /** The groups in display order. */
    val groups: List<ExampleGroup>

    /** Every listing of a file: the sets of every group, in the order of the index. */
    private val listings: List<ExampleSet>

    /** All sets, one per file (the first listing of a file listed twice), in the order of the index. */
    val sets: List<ExampleSet>

    init {
        val index = jsonObject(parseJson(bundled(INDEX)), INDEX)
        val groups = ArrayList<ExampleGroup>()
        val files = ArrayList<Pair<ExampleGroup, String>>()
        for (g in index.list("groups", INDEX)) {
            val go = jsonObject(g, INDEX)
            // the sources are on the sets (Manfred), as in ArrView and PoCoView
            require("links" !in go) { "$INDEX: group '${go["id"]}' has links; they belong to its sets" }
            val group = ExampleGroup(go.string("id", INDEX), go.string("title", INDEX), go.optString("info", INDEX), go.flag("checkNeeded", INDEX))
            require(groups.none { it.id == group.id }) { "$INDEX: group id '${group.id}' twice" }
            groups += group
            val paths = go.list("files", INDEX).map { it as? String ?: error("$INDEX: file names must be strings") }
            require(paths.size == paths.toSet().size) { "$INDEX: a file twice in '$group'" }
            for (p in paths) files += group to p
        }
        // a file listed twice is parsed once; its "group" names one of the groups listing it
        val parsed = HashMap<String, Map<*, *>>()
        val listings = files.map { (group, path) ->
            val o = parsed.getOrPut(path) { jsonObject(parseJson(bundled(path)), path) }
            val titles = files.filter { it.second == path }.map { it.first.title }
            require(o["group"] in titles) { "$path: \"group\" is none of $titles" }
            parseSet(path, o, group)
        }
        this.groups = groups
        this.listings = listings
        this.sets = listings.distinctBy { it.path }
    }

    /** The index file: the groups with their files. */
    const val INDEX = "index.json"

    /** One listing of an example file ([o], parsed) in [group]: the metadata and the members (decoded on demand). */
    private fun parseSet(path: String, o: Map<*, *>, group: ExampleGroup): ExampleSet {
        val n = (o["n"] as? Long)?.toInt() ?: error("$path: \"n\" must be a number")
        val members = o.list("rotation_systems", path).takeIf { it.isNotEmpty() } ?: error("$path: \"rotation_systems\" is empty")
        val properties = o["properties"]?.let { o.list("properties", path) }?.map { p ->
            ExampleProperty.byLabel(p as? String ?: "") ?: error("$path: unknown property $p")
        }?.toSet()
        require((properties != null) == (members.size == 1)) { "$path: \"properties\" is required exactly in a file of one rotation system" }
        return ExampleSet(
            path, o.string("name", path), group, n, o.string("label", path), o.string("description", path),
            o.optString("note", path), o.flag("checkNeeded", path), links(o, path), properties, o.optString("source", path), members,
        )
    }

    private fun bundled(path: String): String =
        GeneratedExamples.FILES[path]?.joinToString("") ?: error("example file $path is not bundled")

    private fun jsonObject(v: Any?, file: String): Map<*, *> = v as? Map<*, *> ?: error("$file: expected a JSON object")

    private fun Map<*, *>.string(key: String, file: String): String = this[key] as? String ?: error("$file: \"$key\" must be a string")

    private fun Map<*, *>.optString(key: String, file: String): String? =
        if (this[key] == null) null else this[key] as? String ?: error("$file: \"$key\" must be a string")

    /** An optional boolean (false if absent). */
    private fun Map<*, *>.flag(key: String, file: String): Boolean =
        this[key]?.let { it as? Boolean ?: error("$file: \"$key\" must be true or false") } ?: false

    private fun Map<*, *>.list(key: String, file: String): List<*> = this[key] as? List<*> ?: error("$file: \"$key\" must be a list")

    /** The optional "links" of [o]. */
    private fun links(o: Map<*, *>, file: String): List<ExampleLink> = (o["links"]?.let { o.list("links", file) } ?: emptyList<Any?>()).map {
        val l = jsonObject(it, file)
        ExampleLink(l.string("title", file), l.string("url", file))
    }

    /** The group with the given [id]. */
    fun group(id: String): ExampleGroup = groups.single { it.id == id }

    /** The set with the given [name] (its first listing), or null. */
    fun byName(name: String): ExampleSet? = sets.firstOrNull { it.name == name }

    /** The sets of [group], in the order of the index. */
    fun inGroup(group: ExampleGroup): List<ExampleSet> = listings.filter { it.group == group }

    /** The example shown at start: the first drawing of K_6. */
    val start: ExampleRef get() = ExampleRef(byName("n6-all")!!, 0)
}
