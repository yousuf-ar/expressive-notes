@file:OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalMaterial3ExpressiveApi::class,
    ExperimentalFoundationApi::class,
)

package com.expressivenotes.app.ui.home

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Label
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Notes
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.RestoreFromTrash
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SelectAll
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material.icons.filled.Unarchive
import androidx.compose.material.icons.filled.ViewAgenda
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MediumFlexibleTopAppBar
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.expressivenotes.app.data.Note
import com.expressivenotes.app.data.NoteWithDetails
import com.expressivenotes.app.data.Tag
import com.expressivenotes.app.ui.HomeViewModel
import com.expressivenotes.app.ui.Section
import com.expressivenotes.app.ui.SortMode
import com.expressivenotes.app.ui.components.ColorPickerContent
import com.expressivenotes.app.ui.components.ConfirmDialog
import com.expressivenotes.app.ui.components.EmptyNotesState
import com.expressivenotes.app.ui.components.EmptySectionState
import com.expressivenotes.app.ui.components.NoResultsState
import com.expressivenotes.app.ui.components.NoteCard
import com.expressivenotes.app.ui.components.TagPickerContent
import com.expressivenotes.app.ui.noteColors
import com.expressivenotes.app.ui.swatchShape
import kotlinx.coroutines.launch

/**
 * The home screen: sections via the navigation drawer (Notes / Archived /
 * Trash), a persistent search field, tag filter chips, five sort modes,
 * grid/list toggle, hold-to-select bulk actions and the expressive
 * floating create toolbar with a vibrant FAB in the bottom-end corner.
 */
@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onOpenEditor: (Long, Boolean) -> Unit,
    onOpenDrawing: (Long) -> Unit,
    onOpenReorder: () -> Unit,
) {
    val notes by viewModel.notes.collectAsState()
    val tags by viewModel.tags.collectAsState()
    val ready by viewModel.ready.collectAsState()
    val section by viewModel.section.collectAsState()
    val query by viewModel.query.collectAsState()
    val tagFilter by viewModel.tagFilter.collectAsState()
    val sortMode by viewModel.sortMode.collectAsState()
    val listView by viewModel.listView.collectAsState()

    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val selected = remember { mutableStateListOf<Long>() }
    val selecting = selected.isNotEmpty()

    var sortMenuOpen by remember { mutableStateOf(false) }
    var selectionMenuOpen by remember { mutableStateOf(false) }
    var colorSheetOpen by remember { mutableStateOf(false) }
    var tagSheetOpen by remember { mutableStateOf(false) }
    var tagToDelete by remember { mutableStateOf<Tag?>(null) }
    var confirmEmptyTrash by remember { mutableStateOf(false) }

    // Selection never survives a section switch.
    LaunchedEffect(section) { selected.clear() }

    fun toggleSelect(id: Long) {
        if (id in selected) selected.remove(id) else selected.add(id)
    }

    fun showSnackbarWithUndo(message: String, undo: () -> Unit) {
        scope.launch {
            val result = snackbarHostState.showSnackbar(
                message,
                actionLabel = "UNDO",
                duration = SnackbarDuration.Short,
            )
            if (result == SnackbarResult.ActionPerformed) undo()
        }
    }

    fun moveToTrash(ids: List<Long>) {
        viewModel.moveToTrash(ids)
        selected.clear()
        val message = if (ids.size == 1) "Note moved to trash" else "${ids.size} notes moved to trash"
        showSnackbarWithUndo(message) { viewModel.restoreFromTrash(ids) }
    }

    fun createAndOpen(type: Int, autoRecord: Boolean) {
        scope.launch {
            val id = viewModel.createNote(type)
            onOpenEditor(id, autoRecord)
        }
    }

    fun createAndDraw() {
        scope.launch {
            val id = viewModel.createNote(Note.TYPE_TEXT)
            onOpenDrawing(id)
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "Expressive Notes",
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.padding(horizontal = 28.dp, vertical = 12.dp),
                )
                NavigationDrawerItem(
                    label = { Text("Notes") },
                    icon = { Icon(Icons.Filled.Notes, contentDescription = null) },
                    selected = section == Section.NOTES && tagFilter == null,
                    onClick = {
                        viewModel.setSection(Section.NOTES)
                        viewModel.setTagFilter(null)
                        scope.launch { drawerState.close() }
                    },
                )
                NavigationDrawerItem(
                    label = { Text("Archived") },
                    icon = { Icon(Icons.Filled.Inventory2, contentDescription = null) },
                    selected = section == Section.ARCHIVED,
                    onClick = {
                        viewModel.setSection(Section.ARCHIVED)
                        scope.launch { drawerState.close() }
                    },
                )
                NavigationDrawerItem(
                    label = { Text("Trash") },
                    icon = { Icon(Icons.Filled.Delete, contentDescription = null) },
                    selected = section == Section.TRASH,
                    onClick = {
                        viewModel.setSection(Section.TRASH)
                        scope.launch { drawerState.close() }
                    },
                )
                HorizontalDivider(Modifier.padding(vertical = 8.dp))
                Text(
                    text = "Tags",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 28.dp, vertical = 4.dp),
                )
                if (tags.isEmpty()) {
                    Text(
                        text = "No tags yet — add them from the editor.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 28.dp, vertical = 4.dp),
                    )
                }
                tags.forEach { tag ->
                    NavigationDrawerItem(
                        label = { Text(tag.name) },
                        icon = {
                            val (container, _) = noteColors(tag.colorIndex)
                            Box(
                                modifier = Modifier
                                    .size(18.dp)
                                    .clip(swatchShape(tag.colorIndex))
                                    .background(container),
                            )
                        },
                        selected = tagFilter == tag.id,
                        onClick = {
                            viewModel.setSection(Section.NOTES)
                            viewModel.setTagFilter(tag.id)
                            scope.launch { drawerState.close() }
                        },
                    )
                }
            }
        },
    ) {
        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                if (selecting) {
                    SelectionTopBar(
                        count = selected.size,
                        section = section,
                        anyUnpinned = notes.any { it.note.id in selected && !it.note.pinned },
                        onClose = { selected.clear() },
                        onSelectAll = {
                            selected.clear()
                            selected.addAll(notes.map { it.note.id })
                        },
                        onPinAll = {
                            viewModel.setPinned(selected.toList(), true)
                            selected.clear()
                        },
                        onUnpinAll = {
                            viewModel.setPinned(selected.toList(), false)
                            selected.clear()
                        },
                        onArchive = {
                            viewModel.setArchived(selected.toList(), true)
                            selected.clear()
                        },
                        onUnarchive = {
                            viewModel.setArchived(selected.toList(), false)
                            selected.clear()
                        },
                        onDelete = { moveToTrash(selected.toList()) },
                        onRestore = {
                            viewModel.restoreFromTrash(selected.toList())
                            selected.clear()
                        },
                        onDeleteForever = {
                            viewModel.deleteNotesCompletely(selected.toList())
                            selected.clear()
                        },
                        onOpenColorSheet = { colorSheetOpen = true },
                        onOpenTagSheet = { tagSheetOpen = true },
                        menuOpen = selectionMenuOpen,
                        onMenuOpenChange = { selectionMenuOpen = it },
                    )
                } else {
                    MediumFlexibleTopAppBar(
                        title = { Text("Expressive Notes") },
                        navigationIcon = {
                            IconButton(onClick = { scope.launch { drawerState.open() } }) {
                                Icon(Icons.Filled.Menu, contentDescription = "Open menu")
                            }
                        },
                        subtitle = {
                            Text(
                                when (section) {
                                    Section.NOTES -> when {
                                        notes.isEmpty() && query.isBlank() ->
                                            "Material 3 Expressive + Dynamic Color"
                                        notes.size == 1 -> "1 note"
                                        else -> "${notes.size} notes"
                                    }
                                    Section.ARCHIVED ->
                                        if (notes.size == 1) "1 archived note" else "${notes.size} archived notes"
                                    Section.TRASH ->
                                        "Trash · notes delete after 30 days"
                                },
                            )
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                        ),
                        actions = {
                            IconButton(onClick = { sortMenuOpen = true }) {
                                Icon(Icons.Filled.MoreVert, contentDescription = "More options")
                            }
                            DropdownMenu(
                                expanded = sortMenuOpen,
                                onDismissRequest = { sortMenuOpen = false },
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Sort by") },
                                    onClick = {},
                                    enabled = false,
                                )
                                SortMode.entries.forEach { mode ->
                                    DropdownMenuItem(
                                        text = { Text(mode.label) },
                                        onClick = {
                                            viewModel.setSortMode(mode)
                                            sortMenuOpen = false
                                        },
                                        trailingIcon = {
                                            if (sortMode == mode) {
                                                Icon(Icons.Filled.Check, contentDescription = null)
                                            }
                                        },
                                    )
                                }
                                if (sortMode == SortMode.MANUAL) {
                                    DropdownMenuItem(
                                        text = { Text("Reorder notes") },
                                        onClick = {
                                            sortMenuOpen = false
                                            onOpenReorder()
                                        },
                                        leadingIcon = {
                                            Icon(Icons.Filled.Sort, contentDescription = null)
                                        },
                                    )
                                }
                                HorizontalDivider()
                                DropdownMenuItem(
                                    text = { Text(if (listView) "Switch to grid" else "Switch to list") },
                                    onClick = {
                                        viewModel.toggleListView()
                                        sortMenuOpen = false
                                    },
                                    leadingIcon = {
                                        Icon(
                                            if (listView) Icons.Filled.GridView else Icons.Filled.ViewAgenda,
                                            contentDescription = null,
                                        )
                                    },
                                )
                                if (section == Section.TRASH) {
                                    DropdownMenuItem(
                                        text = { Text("Empty trash") },
                                        onClick = {
                                            confirmEmptyTrash = true
                                            sortMenuOpen = false
                                        },
                                        leadingIcon = {
                                            Icon(Icons.Filled.DeleteForever, contentDescription = null)
                                        },
                                    )
                                }
                            }
                        },
                    )
                }
            },
            floatingActionButton = {
                if (!selecting) {
                    HorizontalFloatingToolbar(
                        expanded = true,
                        modifier = Modifier.padding(horizontal = 8.dp),
                        floatingActionButton = {
                            FloatingToolbarDefaults.VibrantFloatingActionButton(
                                onClick = { createAndOpen(Note.TYPE_TEXT, false) },
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = "New note")
                            }
                        },
                    ) {
                        IconButton(
                            onClick = { createAndOpen(Note.TYPE_TEXT, true) },
                        ) {
                            Icon(Icons.Filled.Mic, contentDescription = "New voice note")
                        }
                        IconButton(onClick = { createAndDraw() }) {
                            Icon(Icons.Filled.Brush, contentDescription = "New drawing")
                        }
                        IconButton(
                            onClick = { createAndOpen(Note.TYPE_LIST, false) },
                        ) {
                            Icon(Icons.Filled.Checklist, contentDescription = "New checklist")
                        }
                    }
                }
            },
        ) { padding ->
            Column(
                Modifier
                    .fillMaxSize()
                    .padding(padding),
            ) {
                if (!selecting) {
                    OutlinedTextField(
                        value = query,
                        onValueChange = viewModel::setQuery,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        placeholder = { Text("Search notes, lists and tags") },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                        trailingIcon = {
                            if (query.isNotBlank()) {
                                IconButton(onClick = { viewModel.setQuery("") }) {
                                    Icon(Icons.Filled.Close, contentDescription = "Clear search")
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(28.dp),
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        FilterChip(
                            selected = tagFilter == null,
                            onClick = { viewModel.setTagFilter(null) },
                            label = { Text("All") },
                        )
                        tags.forEach { tag ->
                            FilterChip(
                                selected = tagFilter == tag.id,
                                onClick = { viewModel.setTagFilter(tag.id) },
                                label = { Text(tag.name) },
                                leadingIcon = {
                                    val (container, _) = noteColors(tag.colorIndex)
                                    Box(
                                        modifier = Modifier
                                            .size(14.dp)
                                            .clip(swatchShape(tag.colorIndex))
                                            .background(container),
                                    )
                                },
                            )
                        }
                    }
                }

                when {
                    !ready -> Box(
                        Modifier
                            .fillMaxSize()
                            .padding(top = 96.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        LoadingIndicator()
                    }
                    notes.isEmpty() && query.isNotBlank() -> NoResultsState(query)
                    notes.isEmpty() && section == Section.TRASH -> EmptySectionState(
                        title = "Trash is empty",
                        subtitle = "Deleted notes rest here for 30 days before they are removed for good.",
                    )
                    notes.isEmpty() && section == Section.ARCHIVED -> EmptySectionState(
                        title = "Nothing archived",
                        subtitle = "Archive notes to tuck them away without deleting them.",
                    )
                    notes.isEmpty() && tagFilter != null -> EmptySectionState(
                        title = "No notes with this tag",
                        subtitle = "Add the tag from the note editor.",
                    )
                    notes.isEmpty() -> EmptyNotesState()
                    listView -> LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(notes, key = { it.note.id }) { details ->
                            NoteCard(
                                details = details,
                                selected = details.note.id in selected,
                                statusLabel = statusLabelFor(section, details),
                                onClick = {
                                    if (selecting) toggleSelect(details.note.id)
                                    else onOpenEditor(details.note.id, false)
                                },
                                onLongClick = { toggleSelect(details.note.id) },
                                onPinToggle = {
                                    if (!selecting) viewModel.togglePin(details.note)
                                },
                            )
                        }
                    }
                    else -> LazyVerticalStaggeredGrid(
                        columns = StaggeredGridCells.Fixed(2),
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 132.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalItemSpacing = 12.dp,
                    ) {
                        items(notes, key = { it.note.id }) { details ->
                            NoteCard(
                                details = details,
                                selected = details.note.id in selected,
                                statusLabel = statusLabelFor(section, details),
                                onClick = {
                                    if (selecting) toggleSelect(details.note.id)
                                    else onOpenEditor(details.note.id, false)
                                },
                                onLongClick = { toggleSelect(details.note.id) },
                                onPinToggle = {
                                    if (!selecting) viewModel.togglePin(details.note)
                                },
                            )
                        }
                    }
                }
            }
        }
    }

    // ------------------------------------------------------ sheets & dialogs

    if (colorSheetOpen) {
        ModalBottomSheet(onDismissRequest = { colorSheetOpen = false }) {
            Text(
                text = "Color ${selected.size} note${if (selected.size == 1) "" else "s"}",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(horizontal = 24.dp),
            )
            ColorPickerContent(
                selected = 0,
                onSelect = { index ->
                    viewModel.setColor(selected.toList(), index)
                    colorSheetOpen = false
                    selected.clear()
                },
            )
            Spacer(Modifier.height(24.dp))
        }
    }

    if (tagSheetOpen) {
        ModalBottomSheet(onDismissRequest = { tagSheetOpen = false }) {
            TagPickerContent(
                tags = tags,
                assignedIds = emptySet(),
                onToggle = { tagId -> viewModel.bulkAddTag(tagId, selected.toList()) },
                onCreate = { name ->
                    scope.launch {
                        val tagId = viewModel.createTag(name)
                        viewModel.bulkAddTag(tagId, selected.toList())
                    }
                },
                onDelete = { tagToDelete = it },
            )
            Spacer(Modifier.height(24.dp))
        }
    }

    tagToDelete?.let { tag ->
        ConfirmDialog(
            title = "Delete \"${tag.name}\"?",
            text = "The tag is removed from all notes. Notes themselves stay.",
            confirmLabel = "Delete",
            onConfirm = { viewModel.deleteTag(tag) },
            onDismiss = { tagToDelete = null },
        )
    }

    if (confirmEmptyTrash) {
        ConfirmDialog(
            title = "Empty trash?",
            text = "All notes in the trash are deleted permanently. This cannot be undone.",
            confirmLabel = "Empty trash",
            onConfirm = { viewModel.emptyTrash() },
            onDismiss = { confirmEmptyTrash = false },
        )
    }
}

private fun statusLabelFor(section: Section, details: NoteWithDetails): String? =
    when (section) {
        Section.ARCHIVED -> "Archived"
        Section.TRASH ->
            if (details.note.trashedAt > 0L) "Deleted" else "In trash"
        Section.NOTES -> null
    }

/** Compact top app bar shown while notes are selected. */
@Composable
private fun SelectionTopBar(
    count: Int,
    section: Section,
    anyUnpinned: Boolean,
    onClose: () -> Unit,
    onSelectAll: () -> Unit,
    onPinAll: () -> Unit,
    onUnpinAll: () -> Unit,
    onArchive: () -> Unit,
    onUnarchive: () -> Unit,
    onDelete: () -> Unit,
    onRestore: () -> Unit,
    onDeleteForever: () -> Unit,
    onOpenColorSheet: () -> Unit,
    onOpenTagSheet: () -> Unit,
    menuOpen: Boolean,
    onMenuOpenChange: (Boolean) -> Unit,
) {
    TopAppBar(
        title = { Text("$count selected") },
        navigationIcon = {
            IconButton(onClick = onClose) {
                Icon(Icons.Filled.Close, contentDescription = "Exit selection")
            }
        },
        actions = {
            when (section) {
                Section.NOTES -> {
                    IconButton(onClick = if (anyUnpinned) onPinAll else onUnpinAll) {
                        Icon(
                            if (anyUnpinned) Icons.Filled.PushPin else Icons.Outlined.PushPin,
                            contentDescription = if (anyUnpinned) "Pin selected" else "Unpin selected",
                        )
                    }
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Filled.Delete, contentDescription = "Move selected to trash")
                    }
                }
                Section.ARCHIVED -> {
                    IconButton(onClick = onUnarchive) {
                        Icon(Icons.Filled.Unarchive, contentDescription = "Unarchive selected")
                    }
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Filled.Delete, contentDescription = "Move selected to trash")
                    }
                }
                Section.TRASH -> {
                    IconButton(onClick = onRestore) {
                        Icon(Icons.Filled.RestoreFromTrash, contentDescription = "Restore selected")
                    }
                    IconButton(onClick = onDeleteForever) {
                        Icon(Icons.Filled.DeleteForever, contentDescription = "Delete selected forever")
                    }
                }
            }
            IconButton(onClick = { onMenuOpenChange(true) }) {
                Icon(Icons.Filled.MoreVert, contentDescription = "More selection actions")
            }
            DropdownMenu(
                expanded = menuOpen,
                onDismissRequest = { onMenuOpenChange(false) },
            ) {
                DropdownMenuItem(
                    text = { Text("Select all") },
                    onClick = {
                        onSelectAll()
                        onMenuOpenChange(false)
                    },
                    leadingIcon = { Icon(Icons.Filled.SelectAll, contentDescription = null) },
                )
                if (section == Section.NOTES) {
                    DropdownMenuItem(
                        text = { Text("Archive") },
                        onClick = {
                            onArchive()
                            onMenuOpenChange(false)
                        },
                        leadingIcon = { Icon(Icons.Filled.Archive, contentDescription = null) },
                    )
                    DropdownMenuItem(
                        text = { Text("Color") },
                        onClick = {
                            onOpenColorSheet()
                            onMenuOpenChange(false)
                        },
                        leadingIcon = { Icon(Icons.Filled.Palette, contentDescription = null) },
                    )
                    DropdownMenuItem(
                        text = { Text("Tags") },
                        onClick = {
                            onOpenTagSheet()
                            onMenuOpenChange(false)
                        },
                        leadingIcon = { Icon(Icons.Filled.Label, contentDescription = null) },
                    )
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
        ),
    )
}
