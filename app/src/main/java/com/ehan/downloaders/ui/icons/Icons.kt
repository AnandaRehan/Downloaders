package com.ehan.downloaders.ui.icons

import androidx.compose.ui.graphics.vector.ImageVector

/** Ikon buatan sendiri (pengganti androidx.compose.material:material-icons-*). */
object Icons {

    // Navigasi dan tautan -------------------------------------------
    val ArrowBack: ImageVector by lazy { arrowBackIcon() }
    val ArrowDownward: ImageVector by lazy { arrowDownwardIcon() }
    val Close: ImageVector by lazy { closeIcon() }
    val Home: ImageVector by lazy { homeIcon() }
    val HomeFill: ImageVector by lazy { homeFillIcon() }
    val Refresh: ImageVector by lazy { refreshIcon() }
    val OpenInNew: ImageVector by lazy { openInNewIcon() }
    val Link: ImageVector by lazy { linkIcon() }
    val Link2: ImageVector by lazy { link2Icon() }
    val History: ImageVector by lazy { historyIcon() }
    val Search: ImageVector by lazy { searchIcon() }

    // Media ---------------------------------------------------------
    val PlayArrow: ImageVector by lazy { playArrowIcon() }
    val PlayArrowFill: ImageVector by lazy { playArrowFillIcon() }
    val Pause: ImageVector by lazy { pauseIcon() }
    val PauseFill: ImageVector by lazy { pauseFillIcon() }
    val VolumeUp: ImageVector by lazy { volumeUpIcon() }
    val VolumeUpFill: ImageVector by lazy { volumeUpFillIcon() }
    val VolumeOff: ImageVector by lazy { volumeOffIcon() }
    val VolumeOffFill: ImageVector by lazy { volumeOffFillIcon() }
    val MusicNote: ImageVector by lazy { musicNoteIcon() }
    val VideoFile: ImageVector by lazy { videoFileIcon() }
    val AudioFile: ImageVector by lazy { audioFileIcon() }
    val Photo: ImageVector by lazy { photoIcon() }
    val Imagesmode: ImageVector by lazy { imagesmodeIcon() }
    val ImagesmodeFill: ImageVector by lazy { imagesmodeFillIcon() }
    val LayersFill: ImageVector by lazy { layersFillIcon() }
    val VideoFrameSave: ImageVector by lazy { videoFrameSaveIcon() }

    // Aksi ----------------------------------------------------------
    val Add: ImageVector by lazy { addIcon() }
    val Remove: ImageVector by lazy { removeIcon() }
    val Delete: ImageVector by lazy { deleteIcon() }
    val Edit: ImageVector by lazy { editIcon() }
    val Key: ImageVector by lazy { keyIcon() }
    val Visibility: ImageVector by lazy { visibilityIcon() }
    val VisibilityOff: ImageVector by lazy { visibilityOffIcon() }
    val MoreVert: ImageVector by lazy { moreVertIcon() }
    val Send: ImageVector by lazy { sendIcon() }
    val Settings: ImageVector by lazy { settingsIcon() }
    val SettingsFill: ImageVector by lazy { settingsFillIcon() }
    val Share: ImageVector by lazy { shareIcon() }
    val ShareFill: ImageVector by lazy { shareFillIcon() }
    val Info: ImageVector by lazy { infoIcon() }
    val CopyAll: ImageVector by lazy { copyAllIcon() }
    val ContentCopy: ImageVector by lazy { contentCopyIcon() }
    val ContentPaste: ImageVector by lazy { contentPasteIcon() }
    val Download: ImageVector by lazy { downloadIcon() }
    val Download2: ImageVector by lazy { download2Icon() }
    val Download2Fill: ImageVector by lazy { download2FillIcon() }
    val SaveAs: ImageVector by lazy { saveAsIcon() }
}
