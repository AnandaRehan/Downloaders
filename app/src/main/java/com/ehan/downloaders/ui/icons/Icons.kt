package com.ehan.downloaders.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/** Ikon buatan sendiri (pengganti androidx.compose.material:material-icons-*). */
object Icons {

  val ArrowBack: ImageVector
    get() {
      if (_ArrowBack != null) {
        return _ArrowBack!!
      }
      _ArrowBack =
        ImageVector.Builder(
            name = "ArrowBack",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
          autoMirror = true,
          )
          .apply {
            path(
              fill = SolidColor(Color.Black),
              fillAlpha = 1f,
              stroke = null,
              strokeAlpha = 1f,
              strokeLineWidth = 1f,
              strokeLineCap = StrokeCap.Butt,
              strokeLineJoin = StrokeJoin.Bevel,
              strokeLineMiter = 1f,
              pathFillType = PathFillType.NonZero,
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
          }
          .build()
      return _ArrowBack!!
    }

    val ArrowDownward: ImageVector
  get() {
    if (_ArrowDownward != null) {
      return _ArrowDownward!!
    }
    _ArrowDownward =
      ImageVector.Builder(
          name = "arrow_downward",
          defaultWidth = 24.dp,
          defaultHeight = 24.dp,
          viewportWidth = 24f,
          viewportHeight = 24f,
        )
        .apply {
          path(
            fill = SolidColor(Color.Black),
            fillAlpha = 1f,
            stroke = null,
            strokeAlpha = 1f,
            strokeLineWidth = 1f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Bevel,
            strokeLineMiter = 1f,
            pathFillType = PathFillType.Companion.NonZero,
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
        }
        .build()
    return _ArrowDownward!!
  }

  val CopyAll: ImageVector
  get() {
    if (_CopyAll != null) {
      return _CopyAll!!
    }
    _CopyAll =
      ImageVector.Builder(
          name = "copy_all",
          defaultWidth = 24.dp,
          defaultHeight = 24.dp,
          viewportWidth = 24f,
          viewportHeight = 24f,
        )
        .apply {
          path(
            fill = SolidColor(Color.Black),
            fillAlpha = 1f,
            stroke = null,
            strokeAlpha = 1f,
            strokeLineWidth = 1f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Bevel,
            strokeLineMiter = 1f,
            pathFillType = PathFillType.Companion.NonZero,
          ) {
            moveTo(3f, 18.5f)
            verticalLineToRelative(-2f)
            horizontalLineTo(5f)
            verticalLineToRelative(2f)
            horizontalLineTo(3f)
            close()
            moveTo(3f, 15f)
            verticalLineTo(13f)
            horizontalLineTo(5f)
            verticalLineToRelative(2f)
            horizontalLineTo(3f)
            close()
            moveTo(3f, 11.5f)
            verticalLineToRelative(-2f)
            horizontalLineTo(5f)
            verticalLineToRelative(2f)
            horizontalLineTo(3f)
            close()
            moveTo(6.5f, 22f)
            verticalLineTo(20f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(-2f)
            close()
            moveTo(9f, 18f)
            quadTo(8.18f, 18f, 7.59f, 17.41f)
            reflectiveQuadTo(7f, 16f)
            verticalLineTo(4f)
            quadTo(7f, 3.17f, 7.59f, 2.59f)
            reflectiveQuadTo(9f, 2f)
            horizontalLineToRelative(9f)
            quadToRelative(0.82f, 0f, 1.41f, 0.59f)
            reflectiveQuadTo(20f, 4f)
            verticalLineTo(16f)
            quadToRelative(0f, 0.82f, -0.59f, 1.41f)
            reflectiveQuadTo(18f, 18f)
            horizontalLineTo(9f)
            close()
            moveTo(9f, 16f)
            horizontalLineToRelative(9f)
            verticalLineTo(4f)
            horizontalLineTo(9f)
            verticalLineTo(16f)
            close()
            moveToRelative(1f, 6f)
            verticalLineTo(20f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(2f)
            horizontalLineTo(10f)
            close()
            moveTo(5f, 22f)
            quadTo(4.18f, 22f, 3.59f, 21.41f)
            reflectiveQuadTo(3f, 20f)
            horizontalLineTo(5f)
            verticalLineToRelative(2f)
            close()
            moveToRelative(8.5f, 0f)
            verticalLineTo(20f)
            horizontalLineToRelative(2f)
            quadToRelative(0f, 0.82f, -0.59f, 1.41f)
            reflectiveQuadTo(13.5f, 22f)
            close()
            moveTo(3f, 8f)
            quadTo(3f, 7.18f, 3.59f, 6.59f)
            reflectiveQuadTo(5f, 6f)
            verticalLineTo(8f)
            horizontalLineTo(3f)
            close()
            moveToRelative(10.5f, 2f)
            close()
          }
        }
        .build()
    return _CopyAll!!
  }

  val ContentCopy: ImageVector
  get() {
    if (_ContentCopy != null) {
      return _ContentCopy!!
    }
    _ContentCopy =
      ImageVector.Builder(
          name = "content_copy",
          defaultWidth = 24.dp,
          defaultHeight = 24.dp,
          viewportWidth = 24f,
          viewportHeight = 24f,
        )
        .apply {
          path(
            fill = SolidColor(Color.Black),
            fillAlpha = 1f,
            stroke = null,
            strokeAlpha = 1f,
            strokeLineWidth = 1f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Bevel,
            strokeLineMiter = 1f,
            pathFillType = PathFillType.Companion.NonZero,
          ) {
            moveTo(9f, 18f)
            quadTo(8.18f, 18f, 7.59f, 17.41f)
            reflectiveQuadTo(7f, 16f)
            verticalLineTo(4f)
            quadTo(7f, 3.17f, 7.59f, 2.59f)
            reflectiveQuadTo(9f, 2f)
            horizontalLineToRelative(9f)
            quadToRelative(0.82f, 0f, 1.41f, 0.59f)
            reflectiveQuadTo(20f, 4f)
            verticalLineTo(16f)
            quadToRelative(0f, 0.82f, -0.59f, 1.41f)
            reflectiveQuadTo(18f, 18f)
            horizontalLineTo(9f)
            close()
            moveTo(9f, 16f)
            horizontalLineToRelative(9f)
            verticalLineTo(4f)
            horizontalLineTo(9f)
            verticalLineTo(16f)
            close()
            moveTo(5f, 22f)
            quadTo(4.18f, 22f, 3.59f, 21.41f)
            reflectiveQuadTo(3f, 20f)
            verticalLineTo(6f)
            horizontalLineTo(5f)
            verticalLineTo(20f)
            horizontalLineTo(16f)
            verticalLineToRelative(2f)
            horizontalLineTo(5f)
            close()
            moveTo(9f, 16f)
            verticalLineTo(4f)
            verticalLineTo(16f)
            close()
          }
        }
        .build()
    return _ContentCopy!!
  }

   val Home: ImageVector
  get() {
    if (_Home != null) {
      return _Home!!
    }
    _Home =
      ImageVector.Builder(
          name = "home",
          defaultWidth = 24.dp,
          defaultHeight = 24.dp,
          viewportWidth = 24f,
          viewportHeight = 24f,
        )
        .apply {
          path(
            fill = SolidColor(Color.Black),
            fillAlpha = 1f,
            stroke = null,
            strokeAlpha = 1f,
            strokeLineWidth = 1f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Bevel,
            strokeLineMiter = 1f,
            pathFillType = PathFillType.Companion.NonZero,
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
        }
        .build()
    return _Home!!
  }


 val HomeFill: ImageVector
  get() {
    if (_HomeFill != null) {
      return _HomeFill!!
    }
    _HomeFill =
      ImageVector.Builder(
          name = "home_fill",
          defaultWidth = 24.dp,
          defaultHeight = 24.dp,
          viewportWidth = 24f,
          viewportHeight = 24f,
        )
        .apply {
          path(
            fill = SolidColor(Color.Black),
            fillAlpha = 1f,
            stroke = null,
            strokeAlpha = 1f,
            strokeLineWidth = 1f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Bevel,
            strokeLineMiter = 1f,
            pathFillType = PathFillType.Companion.NonZero,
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
        }
        .build()
    return _HomeFill!!
  }

  val LayersFill: ImageVector
  get() {
    if (_LayersFill != null) {
      return _LayersFill!!
    }
    _LayersFill =
      ImageVector.Builder(
          name = "layers_fill",
          defaultWidth = 24.dp,
          defaultHeight = 24.dp,
          viewportWidth = 24f,
          viewportHeight = 24f,
        )
        .apply {
          path(
            fill = SolidColor(Color.Black),
            fillAlpha = 1f,
            stroke = null,
            strokeAlpha = 1f,
            strokeLineWidth = 1f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Bevel,
            strokeLineMiter = 1f,
            pathFillType = PathFillType.Companion.NonZero,
          ) {
            moveTo(12f, 21.05f)
            lineToRelative(-9f, -7f)
            lineTo(4.65f, 12.8f)
            lineTo(12f, 18.5f)
            lineToRelative(7.35f, -5.7f)
            lineTo(21f, 14.05f)
            lineToRelative(-9f, 7f)
            close()
            moveTo(12f, 16f)
            lineTo(3f, 9f)
            lineTo(12f, 2f)
            lineToRelative(9f, 7f)
            lineToRelative(-9f, 7f)
            close()
          }
        }
        .build()
    return _LayersFill!!
  }

  val Refresh: ImageVector
    get() {
      if (_Refresh != null) {
        return _Refresh!!
      }
      _Refresh =
        ImageVector.Builder(
            name = "Refresh",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
          )
          .apply {
            path(
              fill = SolidColor(Color.Black),
              fillAlpha = 1f,
              stroke = null,
              strokeAlpha = 1f,
              strokeLineWidth = 1f,
              strokeLineCap = StrokeCap.Butt,
              strokeLineJoin = StrokeJoin.Bevel,
              strokeLineMiter = 1f,
              pathFillType = PathFillType.NonZero,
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
          }
          .build()
      return _Refresh!!
    }

  val Add: ImageVector
    get() {
      if (_Add != null) {
        return _Add!!
      }
      _Add =
        ImageVector.Builder(
            name = "Add",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
          )
          .apply {
            path(
              fill = SolidColor(Color.Black),
              fillAlpha = 1f,
              stroke = null,
              strokeAlpha = 1f,
              strokeLineWidth = 1f,
              strokeLineCap = StrokeCap.Butt,
              strokeLineJoin = StrokeJoin.Bevel,
              strokeLineMiter = 1f,
              pathFillType = PathFillType.NonZero,
            ) {
            moveTo(19f, 13f)
            horizontalLineToRelative(-6f)
            verticalLineToRelative(6f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(-6f)
            horizontalLineTo(5f)
            verticalLineToRelative(-2f)
            horizontalLineToRelative(6f)
            verticalLineTo(5f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(6f)
            horizontalLineToRelative(6f)
            verticalLineToRelative(2f)
            close()
            }
          }
          .build()
      return _Add!!
    }

  val Delete: ImageVector
    get() {
      if (_Delete != null) {
        return _Delete!!
      }
      _Delete =
        ImageVector.Builder(
            name = "Delete",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
          )
          .apply {
            path(
              fill = SolidColor(Color.Black),
              fillAlpha = 1f,
              stroke = null,
              strokeAlpha = 1f,
              strokeLineWidth = 1f,
              strokeLineCap = StrokeCap.Butt,
              strokeLineJoin = StrokeJoin.Bevel,
              strokeLineMiter = 1f,
              pathFillType = PathFillType.NonZero,
            ) {
            moveTo(6f, 19f)
            curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
            horizontalLineToRelative(8f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            verticalLineTo(7f)
            horizontalLineTo(6f)
            verticalLineToRelative(12f)
            close()
            moveTo(19f, 4f)
            horizontalLineToRelative(-3.5f)
            lineToRelative(-1f, -1f)
            horizontalLineToRelative(-5f)
            lineToRelative(-1f, 1f)
            horizontalLineTo(5f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(14f)
            verticalLineTo(4f)
            close()
            }
          }
          .build()
      return _Delete!!
    }

  val Edit: ImageVector
    get() {
      if (_Edit != null) {
        return _Edit!!
      }
      _Edit =
        ImageVector.Builder(
            name = "Edit",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
          )
          .apply {
            path(
              fill = SolidColor(Color.Black),
              fillAlpha = 1f,
              stroke = null,
              strokeAlpha = 1f,
              strokeLineWidth = 1f,
              strokeLineCap = StrokeCap.Butt,
              strokeLineJoin = StrokeJoin.Bevel,
              strokeLineMiter = 1f,
              pathFillType = PathFillType.NonZero,
            ) {
            moveTo(3f, 17.25f)
            verticalLineTo(21f)
            horizontalLineToRelative(3.75f)
            lineTo(17.81f, 9.94f)
            lineToRelative(-3.75f, -3.75f)
            lineTo(3f, 17.25f)
            close()
            moveTo(20.71f, 7.04f)
            curveToRelative(0.39f, -0.39f, 0.39f, -1.02f, 0f, -1.41f)
            lineToRelative(-2.34f, -2.34f)
            curveToRelative(-0.39f, -0.39f, -1.02f, -0.39f, -1.41f, 0f)
            lineToRelative(-1.83f, 1.83f)
            lineToRelative(3.75f, 3.75f)
            lineToRelative(1.83f, -1.83f)
            close()
            }
          }
          .build()
      return _Edit!!
    }

  val MoreVert: ImageVector
    get() {
      if (_MoreVert != null) {
        return _MoreVert!!
      }
      _MoreVert =
        ImageVector.Builder(
            name = "MoreVert",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
          )
          .apply {
            path(
              fill = SolidColor(Color.Black),
              fillAlpha = 1f,
              stroke = null,
              strokeAlpha = 1f,
              strokeLineWidth = 1f,
              strokeLineCap = StrokeCap.Butt,
              strokeLineJoin = StrokeJoin.Bevel,
              strokeLineMiter = 1f,
              pathFillType = PathFillType.NonZero,
            ) {
            moveTo(12f, 8f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            reflectiveCurveToRelative(-0.9f, -2f, -2f, -2f)
            reflectiveCurveToRelative(-2f, 0.9f, -2f, 2f)
            reflectiveCurveToRelative(0.9f, 2f, 2f, 2f)
            close()
            moveToRelative(0f, 2f)
            curveToRelative(-1.1f, 0f, -2f, 0.9f, -2f, 2f)
            reflectiveCurveToRelative(0.9f, 2f, 2f, 2f)
            reflectiveCurveToRelative(2f, -0.9f, 2f, -2f)
            reflectiveCurveToRelative(-0.9f, -2f, -2f, -2f)
            close()
            moveToRelative(0f, 6f)
            curveToRelative(-1.1f, 0f, -2f, 0.9f, -2f, 2f)
            reflectiveCurveToRelative(0.9f, 2f, 2f, 2f)
            reflectiveCurveToRelative(2f, -0.9f, 2f, -2f)
            reflectiveCurveToRelative(-0.9f, -2f, -2f, -2f)
            close()
            }
          }
          .build()
      return _MoreVert!!
    }

  val PlayArrow: ImageVector
    get() {
      if (_PlayArrow != null) {
        return _PlayArrow!!
      }
      _PlayArrow =
        ImageVector.Builder(
            name = "PlayArrow",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
          )
          .apply {
            path(
              fill = SolidColor(Color.Black),
              fillAlpha = 1f,
              stroke = null,
              strokeAlpha = 1f,
              strokeLineWidth = 1f,
              strokeLineCap = StrokeCap.Butt,
              strokeLineJoin = StrokeJoin.Bevel,
              strokeLineMiter = 1f,
              pathFillType = PathFillType.NonZero,
            ) {
            moveTo(8f, 5f)
            verticalLineToRelative(14f)
            lineToRelative(11f, -7f)
            close()
            }
          }
          .build()
      return _PlayArrow!!
    }

    val Send: ImageVector
      get() {
          if (_Send != null) {
              return _Send!!
          }
          _Send =
            ImageVector.Builder(
                name = "Send",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f,
           )
           .apply {
                path(
                    fill = SolidColor(Color.Black),
                    fillAlpha = 1f,
                    stroke = null,
                    strokeAlpha = 1f,
                    strokeLineWidth = 1f,
                    strokeLineCap = StrokeCap.Butt,
                    strokeLineJoin = StrokeJoin.Bevel,
                     strokeLineMiter = 1f,
                    pathFillType = PathFillType.Companion.NonZero,
                ) {
                    moveTo(3f, 20f)
                    verticalLineTo(14f)
                    lineToRelative(8f, -2f)
                    lineTo(3f, 10f)
                    verticalLineTo(4f)
                    lineToRelative(19f, 8f)
                    lineTo(3f, 20f)
                    close()
                }
            }
            .build()
          return _Send!!
      }

    val Settings: ImageVector
  get() {
    if (_Settings != null) {
      return _Settings!!
    }
    _Settings =
      ImageVector.Builder(
          name = "settings",
          defaultWidth = 24.dp,
          defaultHeight = 24.dp,
          viewportWidth = 24f,
          viewportHeight = 24f,
        )
        .apply {
          path(
            fill = SolidColor(Color.Black),
            fillAlpha = 1f,
            stroke = null,
            strokeAlpha = 1f,
            strokeLineWidth = 1f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Bevel,
            strokeLineMiter = 1f,
            pathFillType = PathFillType.Companion.NonZero,
          ) {
            moveTo(9.25f, 22f)
            lineTo(8.85f, 18.8f)
            quadTo(8.53f, 18.68f, 8.24f, 18.5f)
            reflectiveQuadTo(7.68f, 18.13f)
            lineTo(4.7f, 19.38f)
            lineTo(1.95f, 14.63f)
            lineTo(4.53f, 12.68f)
            quadTo(4.5f, 12.5f, 4.5f, 12.34f)
            quadToRelative(0f, -0.16f, 0f, -0.34f)
            reflectiveQuadToRelative(0f, -0.34f)
            reflectiveQuadTo(4.53f, 11.33f)
            lineTo(1.95f, 9.38f)
            lineTo(4.7f, 4.63f)
            lineTo(7.68f, 5.88f)
            quadTo(7.95f, 5.68f, 8.25f, 5.5f)
            reflectiveQuadTo(8.85f, 5.2f)
            lineTo(9.25f, 2f)
            horizontalLineToRelative(5.5f)
            lineToRelative(0.4f, 3.2f)
            quadToRelative(0.33f, 0.13f, 0.61f, 0.3f)
            reflectiveQuadToRelative(0.56f, 0.38f)
            lineTo(19.3f, 4.63f)
            lineToRelative(2.75f, 4.75f)
            lineToRelative(-2.57f, 1.95f)
            quadToRelative(0.02f, 0.18f, 0.02f, 0.34f)
            reflectiveQuadToRelative(0f, 0.34f)
            reflectiveQuadToRelative(0f, 0.34f)
            reflectiveQuadToRelative(-0.05f, 0.34f)
            lineToRelative(2.57f, 1.95f)
            lineToRelative(-2.75f, 4.75f)
            lineTo(16.33f, 18.13f)
            quadToRelative(-0.27f, 0.2f, -0.57f, 0.38f)
            reflectiveQuadToRelative(-0.6f, 0.3f)
            lineTo(14.75f, 22f)
            horizontalLineTo(9.25f)
            close()
            moveTo(11f, 20f)
            horizontalLineToRelative(1.98f)
            lineToRelative(0.35f, -2.65f)
            quadToRelative(0.78f, -0.2f, 1.44f, -0.59f)
            reflectiveQuadToRelative(1.21f, -0.94f)
            lineToRelative(2.47f, 1.03f)
            lineToRelative(0.98f, -1.7f)
            lineTo(17.28f, 13.52f)
            quadToRelative(0.13f, -0.35f, 0.17f, -0.74f)
            reflectiveQuadTo(17.5f, 12f)
            reflectiveQuadTo(17.45f, 11.21f)
            quadTo(17.4f, 10.83f, 17.28f, 10.48f)
            lineTo(19.43f, 8.85f)
            lineTo(18.45f, 7.15f)
            lineTo(15.98f, 8.2f)
            quadTo(15.43f, 7.63f, 14.76f, 7.24f)
            reflectiveQuadTo(13.33f, 6.65f)
            lineTo(13f, 4f)
            horizontalLineTo(11.03f)
            lineTo(10.68f, 6.65f)
            quadTo(9.9f, 6.85f, 9.24f, 7.24f)
            reflectiveQuadTo(8.03f, 8.17f)
            lineTo(5.55f, 7.15f)
            lineTo(4.58f, 8.85f)
            lineToRelative(2.15f, 1.6f)
            quadTo(6.6f, 10.83f, 6.55f, 11.2f)
            reflectiveQuadTo(6.5f, 12f)
            quadToRelative(0f, 0.4f, 0.05f, 0.77f)
            reflectiveQuadToRelative(0.17f, 0.75f)
            lineTo(4.58f, 15.15f)
            lineToRelative(0.98f, 1.7f)
            lineTo(8.03f, 15.8f)
            quadToRelative(0.55f, 0.58f, 1.21f, 0.96f)
            reflectiveQuadToRelative(1.44f, 0.59f)
            lineTo(11f, 20f)
            close()
            moveToRelative(1.05f, -4.5f)
            quadToRelative(1.45f, 0f, 2.47f, -1.03f)
            reflectiveQuadTo(15.55f, 12f)
            reflectiveQuadTo(14.53f, 9.52f)
            reflectiveQuadTo(12.05f, 8.5f)
            quadToRelative(-1.47f, 0f, -2.49f, 1.02f)
            reflectiveQuadTo(8.55f, 12f)
            reflectiveQuadToRelative(1.01f, 2.47f)
            reflectiveQuadToRelative(2.49f, 1.03f)
            close()
            moveTo(12f, 12f)
            close()
          }
        }
        .build()
    return _Settings!!
  }

  val SettingsFill: ImageVector
  get() {
    if (_SettingsFill != null) {
      return _SettingsFill!!
    }
    _SettingsFill =
      ImageVector.Builder(
          name = "settings_fill",
          defaultWidth = 24.dp,
          defaultHeight = 24.dp,
          viewportWidth = 24f,
          viewportHeight = 24f,
        )
        .apply {
          path(
            fill = SolidColor(Color.Black),
            fillAlpha = 1f,
            stroke = null,
            strokeAlpha = 1f,
            strokeLineWidth = 1f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Bevel,
            strokeLineMiter = 1f,
            pathFillType = PathFillType.Companion.NonZero,
          ) {
            moveTo(9.25f, 22f)
            lineTo(8.85f, 18.8f)
            quadTo(8.53f, 18.68f, 8.24f, 18.5f)
            reflectiveQuadTo(7.68f, 18.13f)
            lineTo(4.7f, 19.38f)
            lineTo(1.95f, 14.63f)
            lineTo(4.53f, 12.68f)
            quadTo(4.5f, 12.5f, 4.5f, 12.34f)
            quadToRelative(0f, -0.16f, 0f, -0.34f)
            reflectiveQuadToRelative(0f, -0.34f)
            reflectiveQuadTo(4.53f, 11.33f)
            lineTo(1.95f, 9.38f)
            lineTo(4.7f, 4.63f)
            lineTo(7.68f, 5.88f)
            quadTo(7.95f, 5.68f, 8.25f, 5.5f)
            reflectiveQuadTo(8.85f, 5.2f)
            lineTo(9.25f, 2f)
            horizontalLineToRelative(5.5f)
            lineToRelative(0.4f, 3.2f)
            quadToRelative(0.33f, 0.13f, 0.61f, 0.3f)
            reflectiveQuadToRelative(0.56f, 0.38f)
            lineTo(19.3f, 4.63f)
            lineToRelative(2.75f, 4.75f)
            lineToRelative(-2.57f, 1.95f)
            quadToRelative(0.02f, 0.18f, 0.02f, 0.34f)
            reflectiveQuadToRelative(0f, 0.34f)
            reflectiveQuadToRelative(0f, 0.34f)
            reflectiveQuadToRelative(-0.05f, 0.34f)
            lineToRelative(2.57f, 1.95f)
            lineToRelative(-2.75f, 4.75f)
            lineTo(16.33f, 18.13f)
            quadToRelative(-0.27f, 0.2f, -0.57f, 0.38f)
            reflectiveQuadToRelative(-0.6f, 0.3f)
            lineTo(14.75f, 22f)
            horizontalLineTo(9.25f)
            close()
            moveToRelative(2.8f, -6.5f)
            quadToRelative(1.45f, 0f, 2.47f, -1.03f)
            reflectiveQuadTo(15.55f, 12f)
            reflectiveQuadTo(14.53f, 9.52f)
            reflectiveQuadTo(12.05f, 8.5f)
            quadToRelative(-1.47f, 0f, -2.49f, 1.02f)
            reflectiveQuadTo(8.55f, 12f)
            reflectiveQuadToRelative(1.01f, 2.47f)
            reflectiveQuadToRelative(2.49f, 1.03f)
            close()
          }
        }
        .build()
    return _SettingsFill!!
  }

    val Info: ImageVector
      get() {
          if (_Info != null) {
              return _Info!!
          }
          _Info =
            ImageVector.Builder(
                name = "Info",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f,
            )
            .apply {
                path(
                    fill = SolidColor(Color.Black),
                    fillAlpha = 1f,
                    stroke = null,
                    strokeAlpha = 1f,
                    strokeLineWidth = 1f,
                    strokeLineCap = StrokeCap.Butt,
                    strokeLineJoin = StrokeJoin.Bevel,
                    strokeLineMiter = 1f,
                    pathFillType = PathFillType.Companion.NonZero,
                ) {
                    moveTo(11f, 17f)
                    horizontalLineToRelative(2f)
                    verticalLineTo(11f)
                    horizontalLineTo(11f)
                    verticalLineToRelative(6f)
                    close()
                    moveTo(12.71f, 8.71f)
                    quadTo(13f, 8.42f, 13f, 8f)
                    quadTo(13f, 7.57f, 12.71f, 7.29f)
                    reflectiveQuadTo(12f, 7f)
                    reflectiveQuadTo(11.29f, 7.29f)
                    reflectiveQuadTo(11f, 8f)
                    quadToRelative(0f, 0.42f, 0.29f, 0.71f)
                    reflectiveQuadTo(12f, 9f)
                    reflectiveQuadTo(12.71f, 8.71f)
                    close()
                    moveTo(12f, 22f)
                    quadTo(9.93f, 22f, 8.1f, 21.21f)
                    quadTo(6.28f, 20.43f, 4.93f, 19.08f)
                    quadTo(3.58f, 17.73f, 2.79f, 15.9f)
                    reflectiveQuadTo(2f, 12f)
                    quadTo(2f, 9.92f, 2.79f, 8.1f)
                    quadTo(3.58f, 6.27f, 4.93f, 4.93f)
                    quadTo(6.28f, 3.57f, 8.1f, 2.79f)
                    quadTo(9.93f, 2f, 12f, 2f)
                    reflectiveQuadToRelative(3.9f, 0.79f)
                    reflectiveQuadToRelative(3.17f, 2.14f)
                    quadToRelative(1.35f, 1.35f, 2.14f, 3.17f)
                    quadTo(22f, 9.92f, 22f, 12f)
                    reflectiveQuadToRelative(-0.79f, 3.9f)
                    reflectiveQuadToRelative(-2.14f, 3.17f)
                    quadToRelative(-1.35f, 1.35f, -3.17f, 2.14f)
                    reflectiveQuadTo(12f, 22f)
                    close()
                    moveToRelative(0f, -2f)
                    quadToRelative(3.35f, 0f, 5.68f, -2.32f)
                    reflectiveQuadTo(20f, 12f)
                    reflectiveQuadTo(17.68f, 6.32f)
                    reflectiveQuadTo(12f, 4f)
                    reflectiveQuadTo(6.33f, 6.32f)
                    reflectiveQuadTo(4f, 12f)
                    reflectiveQuadToRelative(2.33f, 5.68f)
                    reflectiveQuadTo(12f, 20f)
                    close()
                    moveToRelative(0f, -8f)
                    close()
                }
            }
            .build()
          return _Info!!
      }
    val Close: ImageVector
  get() {
    if (_Close != null) {
      return _Close!!
    }
    _Close =
      ImageVector.Builder(
          name = "Close",
          defaultWidth = 24.dp,
          defaultHeight = 24.dp,
          viewportWidth = 24f,
          viewportHeight = 24f,
        )
        .apply {
          path(
            fill = SolidColor(Color.Black),
            fillAlpha = 1f,
            stroke = null,
            strokeAlpha = 1f,
            strokeLineWidth = 1f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Bevel,
            strokeLineMiter = 1f,
            pathFillType = PathFillType.Companion.NonZero,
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
        }
        .build()
    return _Close!!
  }

   val ContentPaste: ImageVector
  get() {
    if (_ContentPaste != null) {
      return _ContentPaste!!
    }
    _ContentPaste =
      ImageVector.Builder(
          name = "ContentPaste",
          defaultWidth = 24.dp,
          defaultHeight = 24.dp,
          viewportWidth = 24f,
          viewportHeight = 24f,
        )
        .apply {
          path(
            fill = SolidColor(Color.Black),
            fillAlpha = 1f,
            stroke = null,
            strokeAlpha = 1f,
            strokeLineWidth = 1f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Bevel,
            strokeLineMiter = 1f,
            pathFillType = PathFillType.Companion.NonZero,
          ) {
            moveTo(5f, 21f)
            quadTo(4.18f, 21f, 3.59f, 20.41f)
            reflectiveQuadTo(3f, 19f)
            verticalLineTo(5f)
            quadTo(3f, 4.17f, 3.59f, 3.59f)
            reflectiveQuadTo(5f, 3f)
            horizontalLineTo(9.18f)
            quadTo(9.45f, 2.13f, 10.25f, 1.56f)
            reflectiveQuadTo(12f, 1f)
            quadToRelative(1f, 0f, 1.79f, 0.56f)
            reflectiveQuadTo(14.85f, 3f)
            horizontalLineTo(19f)
            quadToRelative(0.83f, 0f, 1.41f, 0.59f)
            reflectiveQuadTo(21f, 5f)
            verticalLineTo(19f)
            quadToRelative(0f, 0.82f, -0.59f, 1.41f)
            reflectiveQuadTo(19f, 21f)
            horizontalLineTo(5f)
            close()
            moveTo(5f, 19f)
            horizontalLineTo(19f)
            verticalLineTo(5f)
            horizontalLineTo(17f)
            verticalLineTo(8f)
            horizontalLineTo(7f)
            verticalLineTo(5f)
            horizontalLineTo(5f)
            verticalLineTo(19f)
            close()
            moveTo(12.71f, 4.71f)
            quadTo(13f, 4.42f, 13f, 4f)
            quadTo(13f, 3.57f, 12.71f, 3.29f)
            reflectiveQuadTo(12f, 3f)
            reflectiveQuadTo(11.29f, 3.29f)
            reflectiveQuadTo(11f, 4f)
            quadToRelative(0f, 0.42f, 0.29f, 0.71f)
            reflectiveQuadTo(12f, 5f)
            reflectiveQuadTo(12.71f, 4.71f)
            close()
          }
        }
        .build()
    return _ContentPaste!!
  }

   val Link2: ImageVector
  get() {
    if (_Link2 != null) {
      return _Link2!!
    }
    _Link2 =
      ImageVector.Builder(
          name = "Link2",
          defaultWidth = 24.dp,
          defaultHeight = 24.dp,
          viewportWidth = 24f,
          viewportHeight = 24f,
        )
        .apply {
          path(
            fill = SolidColor(Color.Black),
            fillAlpha = 1f,
            stroke = null,
            strokeAlpha = 1f,
            strokeLineWidth = 1f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Bevel,
            strokeLineMiter = 1f,
            pathFillType = PathFillType.Companion.NonZero,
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
        }
        .build()
    return _Link2!!
  }
  val History: ImageVector
  get() {
    if (_History != null) {
      return _History!!
    }
    _History =
      ImageVector.Builder(
          name = "history",
          defaultWidth = 24.dp,
          defaultHeight = 24.dp,
          viewportWidth = 24f,
          viewportHeight = 24f,
        )
        .apply {
          path(
            fill = SolidColor(Color.Black),
            fillAlpha = 1f,
            stroke = null,
            strokeAlpha = 1f,
            strokeLineWidth = 1f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Bevel,
            strokeLineMiter = 1f,
            pathFillType = PathFillType.Companion.NonZero,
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
        }
        .build()
    return _History!!
  }

  val VideoFrameSave: ImageVector
  get() {
    if (_VideoFrameSave != null) {
      return _VideoFrameSave!!
    }
    _VideoFrameSave =
      ImageVector.Builder(
          name = "video_frame_save",
          defaultWidth = 24.dp,
          defaultHeight = 24.dp,
          viewportWidth = 24f,
          viewportHeight = 24f,
        )
        .apply {
          path(
            fill = SolidColor(Color.Black),
            fillAlpha = 1f,
            stroke = null,
            strokeAlpha = 1f,
            strokeLineWidth = 1f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Bevel,
            strokeLineMiter = 1f,
            pathFillType = PathFillType.Companion.NonZero,
          ) {
            moveTo(20f, 10f)
            verticalLineTo(6f)
            horizontalLineTo(16f)
            verticalLineTo(4f)
            horizontalLineToRelative(4f)
            quadToRelative(0.83f, 0f, 1.41f, 0.59f)
            quadTo(22f, 5.18f, 22f, 6f)
            verticalLineToRelative(4f)
            horizontalLineTo(20f)
            close()
            moveTo(2f, 10f)
            verticalLineTo(6f)
            quadTo(2f, 5.18f, 2.59f, 4.59f)
            reflectiveQuadTo(4f, 4f)
            horizontalLineTo(8f)
            verticalLineTo(6f)
            horizontalLineTo(4f)
            verticalLineToRelative(4f)
            horizontalLineTo(2f)
            close()
            moveTo(4f, 20f)
            quadTo(3.18f, 20f, 2.59f, 19.41f)
            reflectiveQuadTo(2f, 18f)
            verticalLineTo(14f)
            horizontalLineTo(4f)
            verticalLineToRelative(4f)
            horizontalLineTo(8f)
            verticalLineToRelative(2f)
            horizontalLineTo(4f)
            close()
            moveTo(9.5f, 16.5f)
            verticalLineToRelative(-9f)
            lineToRelative(7f, 4.5f)
            lineToRelative(-7f, 4.5f)
            close()
            moveTo(15f, 23.98f)
            verticalLineToRelative(-2f)
            horizontalLineToRelative(8f)
            verticalLineToRelative(2f)
            horizontalLineTo(15f)
            close()
            moveTo(19f, 21f)
            lineTo(15f, 17f)
            lineToRelative(1.4f, -1.4f)
            lineTo(18f, 17.15f)
            verticalLineTo(13f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(4.15f)
            lineTo(21.6f, 15.6f)
            lineTo(23f, 17f)
            lineToRelative(-4f, 4f)
            close()
          }
        }
        .build()
    return _VideoFrameSave!!
  }

   val Download2: ImageVector
  get() {
    if (_Download2 != null) {
      return _Download2!!
    }
    _Download2 =
      ImageVector.Builder(
          name = "Download_2",
          defaultWidth = 24.dp,
          defaultHeight = 24.dp,
          viewportWidth = 24f,
          viewportHeight = 24f,
        )
        .apply {
          path(
            fill = SolidColor(Color.Black),
            fillAlpha = 1f,
            stroke = null,
            strokeAlpha = 1f,
            strokeLineWidth = 1f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Bevel,
            strokeLineMiter = 1f,
            pathFillType = PathFillType.Companion.NonZero,
          ) {
            moveTo(12f, 16f)
            lineTo(7f, 11f)
            lineTo(8.4f, 9.55f)
            lineToRelative(2.6f, 2.6f)
            verticalLineTo(4f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(8.15f)
            lineToRelative(2.6f, -2.6f)
            lineTo(17f, 11f)
            lineToRelative(-5f, 5f)
            close()
            moveTo(6f, 20f)
            quadTo(5.18f, 20f, 4.59f, 19.41f)
            reflectiveQuadTo(4f, 18f)
            verticalLineTo(15f)
            horizontalLineTo(6f)
            verticalLineToRelative(3f)
            horizontalLineTo(18f)
            verticalLineTo(15f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(3f)
            quadToRelative(0f, 0.82f, -0.59f, 1.41f)
            reflectiveQuadTo(18f, 20f)
            horizontalLineTo(6f)
            close()
          }
        }
        .build()
    return _Download2!!
  }

  val Download: ImageVector
  get() {
    if (_Download != null) {
      return _Download!!
    }
    _Download =
      ImageVector.Builder(
          name = "download",
          defaultWidth = 24.dp,
          defaultHeight = 24.dp,
          viewportWidth = 24f,
          viewportHeight = 24f,
        )
        .apply {
          path(
            fill = SolidColor(Color.Black),
            fillAlpha = 1f,
            stroke = null,
            strokeAlpha = 1f,
            strokeLineWidth = 1f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Bevel,
            strokeLineMiter = 1f,
            pathFillType = PathFillType.Companion.NonZero,
          ) {
            moveTo(12f, 16f)
            lineTo(7f, 11f)
            lineTo(8.4f, 9.55f)
            lineToRelative(2.6f, 2.6f)
            verticalLineTo(4f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(8.15f)
            lineToRelative(2.6f, -2.6f)
            lineTo(17f, 11f)
            lineToRelative(-5f, 5f)
            close()
            moveTo(6f, 20f)
            quadTo(5.18f, 20f, 4.59f, 19.41f)
            reflectiveQuadTo(4f, 18f)
            verticalLineTo(15f)
            horizontalLineTo(6f)
            verticalLineToRelative(3f)
            horizontalLineTo(18f)
            verticalLineTo(15f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(3f)
            quadToRelative(0f, 0.82f, -0.59f, 1.41f)
            reflectiveQuadTo(18f, 20f)
            horizontalLineTo(6f)
            close()
          }
        }
        .build()
    return _Download!!
  }

  val AudioFile: ImageVector
  get() {
    if (_AudioFile != null) {
      return _AudioFile!!
    }
    _AudioFile =
      ImageVector.Builder(
          name = "audio_file",
          defaultWidth = 24.dp,
          defaultHeight = 24.dp,
          viewportWidth = 24f,
          viewportHeight = 24f,
        )
        .apply {
          path(
            fill = SolidColor(Color.Black),
            fillAlpha = 1f,
            stroke = null,
            strokeAlpha = 1f,
            strokeLineWidth = 1f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Bevel,
            strokeLineMiter = 1f,
            pathFillType = PathFillType.Companion.NonZero,
          ) {
            moveTo(10.75f, 19f)
            quadToRelative(0.95f, 0f, 1.6f, -0.65f)
            reflectiveQuadTo(13f, 16.75f)
            verticalLineTo(13f)
            horizontalLineToRelative(3f)
            verticalLineTo(11f)
            horizontalLineTo(12f)
            verticalLineToRelative(3.88f)
            quadToRelative(-0.27f, -0.2f, -0.59f, -0.29f)
            reflectiveQuadTo(10.75f, 14.5f)
            quadToRelative(-0.95f, 0f, -1.6f, 0.65f)
            reflectiveQuadTo(8.5f, 16.75f)
            reflectiveQuadToRelative(0.65f, 1.6f)
            reflectiveQuadTo(10.75f, 19f)
            close()
            moveTo(6f, 22f)
            quadTo(5.18f, 22f, 4.59f, 21.41f)
            reflectiveQuadTo(4f, 20f)
            verticalLineTo(4f)
            quadTo(4f, 3.17f, 4.59f, 2.59f)
            reflectiveQuadTo(6f, 2f)
            horizontalLineToRelative(8f)
            lineToRelative(6f, 6f)
            verticalLineTo(20f)
            quadToRelative(0f, 0.82f, -0.59f, 1.41f)
            reflectiveQuadTo(18f, 22f)
            horizontalLineTo(6f)
            close()
            moveTo(13f, 9f)
            verticalLineTo(4f)
            horizontalLineTo(6f)
            verticalLineTo(20f)
            horizontalLineTo(18f)
            verticalLineTo(9f)
            horizontalLineTo(13f)
            close()
            moveTo(6f, 4f)
            verticalLineTo(9f)
            verticalLineTo(4f)
            verticalLineTo(9f)
            verticalLineTo(20f)
            verticalLineTo(4f)
            close()
          }
        }
        .build()
    return _AudioFile!!
  }

  val Photo: ImageVector
  get() {
    if (_Photo != null) {
      return _Photo!!
    }
    _Photo =
      ImageVector.Builder(
          name = "photo",
          defaultWidth = 24.dp,
          defaultHeight = 24.dp,
          viewportWidth = 24f,
          viewportHeight = 24f,
        )
        .apply {
          path(
            fill = SolidColor(Color.Black),
            fillAlpha = 1f,
            stroke = null,
            strokeAlpha = 1f,
            strokeLineWidth = 1f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Bevel,
            strokeLineMiter = 1f,
            pathFillType = PathFillType.Companion.NonZero,
          ) {
            moveTo(5f, 21f)
            quadTo(4.18f, 21f, 3.59f, 20.41f)
            reflectiveQuadTo(3f, 19f)
            verticalLineTo(5f)
            quadTo(3f, 4.17f, 3.59f, 3.59f)
            reflectiveQuadTo(5f, 3f)
            horizontalLineTo(19f)
            quadToRelative(0.83f, 0f, 1.41f, 0.59f)
            reflectiveQuadTo(21f, 5f)
            verticalLineTo(19f)
            quadToRelative(0f, 0.82f, -0.59f, 1.41f)
            reflectiveQuadTo(19f, 21f)
            horizontalLineTo(5f)
            close()
            moveTo(5f, 19f)
            horizontalLineTo(19f)
            verticalLineTo(5f)
            horizontalLineTo(5f)
            verticalLineTo(19f)
            close()
            moveTo(6f, 17f)
            horizontalLineTo(18f)
            lineTo(14.25f, 12f)
            lineToRelative(-3f, 4f)
            lineTo(9f, 13f)
            lineTo(6f, 17f)
            close()
            moveTo(5f, 19f)
            verticalLineTo(5f)
            verticalLineTo(19f)
            close()
          }
        }
        .build()
    return _Photo!!
  }

  val VideoFile: ImageVector
  get() {
    if (_VideoFile != null) {
      return _VideoFile!!
    }
    _VideoFile =
      ImageVector.Builder(
          name = "video_file",
          defaultWidth = 24.dp,
          defaultHeight = 24.dp,
          viewportWidth = 24f,
          viewportHeight = 24f,
        )
        .apply {
          path(
            fill = SolidColor(Color.Black),
            fillAlpha = 1f,
            stroke = null,
            strokeAlpha = 1f,
            strokeLineWidth = 1f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Bevel,
            strokeLineMiter = 1f,
            pathFillType = PathFillType.Companion.NonZero,
          ) {
            moveTo(9f, 18f)
            horizontalLineToRelative(4f)
            quadToRelative(0.43f, 0f, 0.71f, -0.29f)
            quadTo(14f, 17.43f, 14f, 17f)
            verticalLineTo(16f)
            lineToRelative(2f, 1.05f)
            verticalLineToRelative(-4.1f)
            lineTo(14f, 14f)
            verticalLineTo(13f)
            quadToRelative(0f, -0.43f, -0.29f, -0.71f)
            reflectiveQuadTo(13f, 12f)
            horizontalLineTo(9f)
            quadTo(8.58f, 12f, 8.29f, 12.29f)
            reflectiveQuadTo(8f, 13f)
            verticalLineToRelative(4f)
            quadToRelative(0f, 0.43f, 0.29f, 0.71f)
            quadTo(8.58f, 18f, 9f, 18f)
            close()
            moveTo(6f, 22f)
            quadTo(5.18f, 22f, 4.59f, 21.41f)
            reflectiveQuadTo(4f, 20f)
            verticalLineTo(4f)
            quadTo(4f, 3.17f, 4.59f, 2.59f)
            reflectiveQuadTo(6f, 2f)
            horizontalLineToRelative(8f)
            lineToRelative(6f, 6f)
            verticalLineTo(20f)
            quadToRelative(0f, 0.82f, -0.59f, 1.41f)
            reflectiveQuadTo(18f, 22f)
            horizontalLineTo(6f)
            close()
            moveTo(13f, 9f)
            verticalLineTo(4f)
            horizontalLineTo(6f)
            verticalLineTo(20f)
            horizontalLineTo(18f)
            verticalLineTo(9f)
            horizontalLineTo(13f)
            close()
            moveTo(6f, 4f)
            verticalLineTo(9f)
            verticalLineTo(4f)
            verticalLineTo(9f)
            verticalLineTo(20f)
            verticalLineTo(4f)
            close()
          }
        }
        .build()
    return _VideoFile!!
  }
}

private var _ArrowBack: ImageVector? = null
private var _ArrowDownward: ImageVector? = null
private var _CopyAll: ImageVector? = null
private var _ContentCopy: ImageVector? = null
private var _Home: ImageVector? = null
private var _HomeFill: ImageVector? = null
private var _LayersFill: ImageVector? = null
private var _Refresh: ImageVector? = null
private var _Add: ImageVector? = null
private var _Delete: ImageVector? = null
private var _Edit: ImageVector? = null
private var _MoreVert: ImageVector? = null
private var _PlayArrow: ImageVector? = null
private var _Send: ImageVector? = null
private var _Settings: ImageVector? = null
private var _SettingsFill: ImageVector? = null
private var _Info: ImageVector? = null
private var _Close: ImageVector? = null
private var _ContentPaste: ImageVector? = null
private var _Link2: ImageVector? = null
private var _History: ImageVector? = null
private var _VideoFrameSave: ImageVector? = null
private var _Download: ImageVector? = null
private var _Download2: ImageVector? = null
private var _AudioFile: ImageVector? = null
private var _VideoFile: ImageVector? = null
private var _Photo: ImageVector? = null
