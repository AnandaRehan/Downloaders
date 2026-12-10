package com.ehan.downloaders.ui.icons

import androidx.compose.ui.graphics.vector.ImageVector

/** Ikon navigasi dan tautan. */

internal fun arrowBackIcon(): ImageVector =
    icon(
        name = "arrow_back",
        autoMirror = true,
    ) {
        moveTo(20f, 11f)
        horizontalLineTo(7.83f)
        lineToRelative(5.59f, -5.59f)
        lineTo(12f, 4f)
        lineToRelative(-8f, 8f)
        lineToRelative(8f, 8f)
        lineToRelative(1.41f, -1.41f)
        lineTo(7.83f, 13f)
        horizontalLineTo(20f)
        verticalLineToRelative(-2f)
        close()
    }

internal fun arrowDownwardIcon(): ImageVector =
    icon(
        name = "arrow_downward",
    ) {
        moveTo(11f, 4f)
        verticalLineTo(16.18f)
        lineTo(5.4f, 10.58f)
        lineTo(4f, 12f)
        lineToRelative(8f, 8f)
        lineToRelative(8f, -8f)
        lineTo(18.6f, 10.58f)
        lineTo(13f, 16.18f)
        verticalLineTo(4f)
        horizontalLineTo(11f)
        close()
    }

internal fun closeIcon(): ImageVector =
    icon(
        name = "close",
    ) {
        moveTo(6.4f, 19f)
        lineTo(5f, 17.6f)
        lineTo(10.6f, 12f)
        lineTo(5f, 6.4f)
        lineTo(6.4f, 5f)
        lineTo(12f, 10.6f)
        lineTo(17.6f, 5f)
        lineTo(19f, 6.4f)
        lineTo(13.4f, 12f)
        lineTo(19f, 17.6f)
        lineTo(17.6f, 19f)
        lineTo(12f, 13.4f)
        lineTo(6.4f, 19f)
        close()
    }

internal fun homeIcon(): ImageVector =
    icon(
        name = "home",
    ) {
        moveTo(6f, 19f)
        horizontalLineTo(9f)
        verticalLineTo(13f)
        horizontalLineToRelative(6f)
        verticalLineToRelative(6f)
        horizontalLineToRelative(3f)
        verticalLineTo(10f)
        lineTo(12f, 5.5f)
        lineTo(6f, 10f)
        verticalLineToRelative(9f)
        close()
        moveTo(4f, 21f)
        verticalLineTo(9f)
        lineTo(12f, 3f)
        lineToRelative(8f, 6f)
        verticalLineTo(21f)
        horizontalLineTo(13f)
        verticalLineTo(15f)
        horizontalLineTo(11f)
        verticalLineToRelative(6f)
        horizontalLineTo(4f)
        close()
        moveToRelative(8f, -8.75f)
        close()
    }

internal fun homeFillIcon(): ImageVector =
    icon(
        name = "home_fill",
    ) {
        moveTo(4f, 21f)
        verticalLineTo(9f)
        lineTo(12f, 3f)
        lineToRelative(8f, 6f)
        verticalLineTo(21f)
        horizontalLineTo(14f)
        verticalLineTo(14f)
        horizontalLineTo(10f)
        verticalLineToRelative(7f)
        horizontalLineTo(4f)
        close()
    }

internal fun refreshIcon(): ImageVector =
    icon(
        name = "refresh",
    ) {
        moveTo(17.65f, 6.35f)
        curveTo(16.2f, 4.9f, 14.21f, 4f, 12f, 4f)
        curveToRelative(-4.42f, 0f, -7.99f, 3.58f, -7.99f, 8f)
        reflectiveCurveToRelative(3.57f, 8f, 7.99f, 8f)
        curveToRelative(3.73f, 0f, 6.84f, -2.55f, 7.73f, -6f)
        horizontalLineToRelative(-2.08f)
        curveToRelative(-0.82f, 2.33f, -3.04f, 4f, -5.65f, 4f)
        curveToRelative(-3.31f, 0f, -6f, -2.69f, -6f, -6f)
        reflectiveCurveToRelative(2.69f, -6f, 6f, -6f)
        curveToRelative(1.66f, 0f, 3.14f, 0.69f, 4.22f, 1.78f)
        lineTo(13f, 11f)
        horizontalLineToRelative(7f)
        verticalLineTo(4f)
        lineToRelative(-2.35f, 2.35f)
        close()
    }

internal fun openInNewIcon(): ImageVector =
    icon(
        name = "open_in_new",
    ) {
        moveTo(5f, 21f)
        quadTo(4.18f, 21f, 3.59f, 20.41f)
        reflectiveQuadTo(3f, 19f)
        verticalLineTo(5f)
        quadTo(3f, 4.17f, 3.59f, 3.59f)
        reflectiveQuadTo(5f, 3f)
        horizontalLineToRelative(7f)
        verticalLineTo(5f)
        horizontalLineTo(5f)
        verticalLineTo(19f)
        horizontalLineTo(19f)
        verticalLineTo(12f)
        horizontalLineToRelative(2f)
        verticalLineToRelative(7f)
        quadToRelative(0f, 0.82f, -0.59f, 1.41f)
        reflectiveQuadTo(19f, 21f)
        horizontalLineTo(5f)
        close()
        moveTo(9.7f, 15.7f)
        lineTo(8.3f, 14.3f)
        lineTo(17.6f, 5f)
        horizontalLineTo(14f)
        verticalLineTo(3f)
        horizontalLineToRelative(7f)
        verticalLineToRelative(7f)
        horizontalLineTo(19f)
        verticalLineTo(6.4f)
        lineTo(9.7f, 15.7f)
        close()
    }

internal fun linkIcon(): ImageVector =
    icon(
        name = "link",
    ) {
        moveTo(11f, 17f)
        horizontalLineTo(7f)
        quadTo(4.93f, 17f, 3.46f, 15.54f)
        reflectiveQuadTo(2f, 12f)
        quadTo(2f, 9.92f, 3.46f, 8.46f)
        reflectiveQuadTo(7f, 7f)
        horizontalLineToRelative(4f)
        verticalLineTo(9f)
        horizontalLineTo(7f)
        quadTo(5.75f, 9f, 4.88f, 9.88f)
        reflectiveQuadTo(4f, 12f)
        reflectiveQuadToRelative(0.88f, 2.13f)
        reflectiveQuadTo(7f, 15f)
        horizontalLineToRelative(4f)
        verticalLineToRelative(2f)
        close()
        moveTo(8f, 13f)
        verticalLineTo(11f)
        horizontalLineToRelative(8f)
        verticalLineToRelative(2f)
        horizontalLineTo(8f)
        close()
        moveToRelative(5f, 4f)
        verticalLineTo(15f)
        horizontalLineToRelative(4f)
        quadToRelative(1.25f, 0f, 2.13f, -0.88f)
        reflectiveQuadTo(20f, 12f)
        reflectiveQuadTo(19.13f, 9.88f)
        reflectiveQuadTo(17f, 9f)
        horizontalLineTo(13f)
        verticalLineTo(7f)
        horizontalLineToRelative(4f)
        quadToRelative(2.07f, 0f, 3.54f, 1.46f)
        reflectiveQuadTo(22f, 12f)
        reflectiveQuadToRelative(-1.46f, 3.54f)
        reflectiveQuadTo(17f, 17f)
        horizontalLineTo(13f)
        close()
    }

internal fun link2Icon(): ImageVector =
    icon(
        name = "link2",
    ) {
        moveTo(7.95f, 21f)
        quadTo(5.9f, 21f, 4.45f, 19.55f)
        reflectiveQuadTo(3f, 16.05f)
        quadToRelative(0f, -1f, 0.38f, -1.9f)
        reflectiveQuadToRelative(1.08f, -1.6f)
        lineTo(7.8f, 9.23f)
        lineToRelative(1.4f, 1.4f)
        lineTo(5.85f, 13.98f)
        quadTo(5.43f, 14.4f, 5.21f, 14.94f)
        reflectiveQuadTo(5f, 16.05f)
        quadToRelative(0f, 1.22f, 0.86f, 2.09f)
        reflectiveQuadTo(7.95f, 19f)
        quadToRelative(0.58f, 0f, 1.13f, -0.21f)
        reflectiveQuadToRelative(0.97f, -0.64f)
        lineTo(13.38f, 14.8f)
        lineToRelative(1.43f, 1.43f)
        lineToRelative(-3.35f, 3.32f)
        quadToRelative(-0.7f, 0.7f, -1.6f, 1.07f)
        reflectiveQuadTo(7.95f, 21f)
        close()
        moveTo(9.93f, 15.5f)
        lineTo(8.5f, 14.08f)
        lineTo(14.08f, 8.5f)
        lineTo(15.5f, 9.92f)
        lineTo(9.93f, 15.5f)
        close()
        moveTo(16.2f, 14.8f)
        lineTo(14.8f, 13.38f)
        lineToRelative(3.35f, -3.33f)
        quadTo(18.58f, 9.63f, 18.78f, 9.1f)
        reflectiveQuadTo(18.98f, 8f)
        quadToRelative(0f, -1.25f, -0.85f, -2.13f)
        quadTo(17.28f, 5f, 16.03f, 5f)
        quadTo(15.45f, 5f, 14.91f, 5.21f)
        quadTo(14.38f, 5.43f, 13.95f, 5.85f)
        lineTo(10.63f, 9.2f)
        lineTo(9.2f, 7.8f)
        lineTo(12.55f, 4.45f)
        quadToRelative(0.7f, -0.7f, 1.6f, -1.07f)
        reflectiveQuadTo(16.05f, 3f)
        quadToRelative(2.05f, 0f, 3.49f, 1.45f)
        reflectiveQuadToRelative(1.44f, 3.52f)
        quadToRelative(0f, 0.98f, -0.36f, 1.88f)
        reflectiveQuadToRelative(-1.06f, 1.6f)
        lineTo(16.2f, 14.8f)
        close()
    }

internal fun historyIcon(): ImageVector =
    icon(
        name = "history",
    ) {
        moveTo(12f, 21f)
        quadTo(8.55f, 21f, 5.99f, 18.71f)
        quadTo(3.43f, 16.43f, 3.05f, 13f)
        horizontalLineTo(5.1f)
        quadToRelative(0.35f, 2.6f, 2.31f, 4.3f)
        reflectiveQuadTo(12f, 19f)
        quadToRelative(2.93f, 0f, 4.96f, -2.04f)
        quadTo(19f, 14.93f, 19f, 12f)
        quadTo(19f, 9.07f, 16.96f, 7.04f)
        reflectiveQuadTo(12f, 5f)
        quadTo(10.28f, 5f, 8.78f, 5.8f)
        reflectiveQuadTo(6.25f, 8f)
        horizontalLineTo(9f)
        verticalLineToRelative(2f)
        horizontalLineTo(3f)
        verticalLineTo(4f)
        horizontalLineTo(5f)
        verticalLineTo(6.35f)
        quadTo(6.28f, 4.75f, 8.11f, 3.88f)
        reflectiveQuadTo(12f, 3f)
        quadToRelative(1.88f, 0f, 3.51f, 0.71f)
        reflectiveQuadToRelative(2.85f, 1.93f)
        reflectiveQuadToRelative(1.93f, 2.85f)
        reflectiveQuadTo(21f, 12f)
        reflectiveQuadToRelative(-0.71f, 3.51f)
        reflectiveQuadToRelative(-1.93f, 2.85f)
        reflectiveQuadToRelative(-2.85f, 1.93f)
        reflectiveQuadTo(12f, 21f)
        close()
        moveToRelative(2.8f, -4.8f)
        lineTo(11f, 12.4f)
        verticalLineTo(7f)
        horizontalLineToRelative(2f)
        verticalLineToRelative(4.6f)
        lineToRelative(3.2f, 3.2f)
        lineToRelative(-1.4f, 1.4f)
        close()
    }

internal fun searchIcon(): ImageVector =
    icon(
        name = "search",
    ) {
        moveTo(15.5f, 14f)
        horizontalLineTo(14.71f)
        lineTo(14.43f, 13.73f)
        curveTo(15.41f, 12.59f, 16f, 11.11f, 16f, 9.5f)
        curveTo(16f, 5.91f, 13.09f, 3f, 9.5f, 3f)
        reflectiveCurveTo(3f, 5.91f, 3f, 9.5f)
        reflectiveCurveTo(5.91f, 16f, 9.5f, 16f)
        curveTo(11.11f, 16f, 12.59f, 15.41f, 13.73f, 14.43f)
        lineTo(14f, 14.71f)
        verticalLineTo(15.5f)
        lineTo(19f, 20.49f)
        lineTo(20.49f, 19f)
        lineTo(15.5f, 14f)
        close()
        moveTo(9.5f, 14f)
        curveTo(7.01f, 14f, 5f, 11.99f, 5f, 9.5f)
        reflectiveCurveTo(7.01f, 5f, 9.5f, 5f)
        reflectiveCurveTo(14f, 7.01f, 14f, 9.5f)
        reflectiveCurveTo(11.99f, 14f, 9.5f, 14f)
        close()
    }
