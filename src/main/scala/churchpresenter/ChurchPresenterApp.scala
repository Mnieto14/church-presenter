package churchpresenter

import scalafx.Includes.*
import scalafx.application.JFXApp3
import scalafx.geometry.Insets
import scalafx.scene.Scene
import scalafx.scene.control.{Button, Label, ListView, ScrollPane, TextArea}
import scalafx.scene.input.KeyCode
import scalafx.scene.layout.{BorderPane, HBox, VBox}
import scalafx.stage.Stage

object ChurchPresenterApp extends JFXApp3:

  final case class DisplaySlide(title: String, body: String)

  private def toSlides(item: ServiceItem): Vector[DisplaySlide] =
    item match
      case ServiceItem.SongItem(song) =>
        song.sections.map(section => DisplaySlide(section.title, section.text))
      case ServiceItem.ScriptureItem(scr) =>
        scr.verses.zipWithIndex.map { (verse, idx) =>
          DisplaySlide(s"${scr.reference} (${scr.translation})", s"${idx + 1}. $verse")
        }
      case ServiceItem.SlideItem(slide) =>
        Vector(DisplaySlide(slide.title, slide.body))

  override def start(): Unit =
    val items = DemoData.serviceOrder.map {
      case ServiceItem.SongItem(song)      => s"Song: ${song.title}"
      case ServiceItem.ScriptureItem(scr)  => s"Scripture: ${scr.reference}"
      case ServiceItem.SlideItem(slide)    => s"Slide: ${slide.title}"
    }

    val listView = new ListView[String](items)
    val previewTitle = new Label("Preview")
    val previewBody = new TextArea:
      editable = false
      wrapText = true
      prefRowCount = 12
    val slideCounter = new Label("Slide 0 / 0")

    val outputTitle = new Label:
      style = "-fx-font-size: 38px; -fx-font-weight: bold;"
      wrapText = true
    val outputBody = new Label:
      style = "-fx-font-size: 52px;"
      wrapText = true

    val audiencePreviewTitle = new Label:
      style = "-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: white;"
      wrapText = true
    val audiencePreviewBody = new Label:
      style = "-fx-font-size: 20px; -fx-text-fill: white;"
      wrapText = true
    val audiencePreviewPane = new BorderPane:
      style = "-fx-background-color: #111111; -fx-border-color: #444444; -fx-border-width: 1; -fx-padding: 12px;"
      prefHeight = 200
      top = audiencePreviewTitle
      center = audiencePreviewBody

    // Section picker — shown only for songs
    val sectionButtonsBox = new HBox:
      spacing = 6
    val sectionPickerScroll = new ScrollPane:
      content = sectionButtonsBox
      fitToWidth = false
      prefHeight = 52
      hbarPolicy = ScrollPane.ScrollBarPolicy.AsNeeded
      vbarPolicy = ScrollPane.ScrollBarPolicy.Never
    val sectionPickerBox = new VBox:
      spacing = 4
      padding = Insets(0, 0, 8, 0)
      children = Seq(new Label("Sections"), sectionPickerScroll)
      visible = false
      managed = false

    var sectionBtns: Vector[Button] = Vector.empty
    var outputStage: Option[Stage] = None
    var currentSlides: Vector[DisplaySlide] = Vector.empty
    var currentSlideIndex = 0

    def updateSectionHighlight(): Unit =
      sectionBtns.zipWithIndex.foreach { (btn, idx) =>
        if idx == currentSlideIndex then
          btn.style = "-fx-background-color: #4a90d9; -fx-text-fill: white; -fx-font-weight: bold;"
        else
          btn.style = ""
      }

    def refreshCurrentSlide(): Unit =
      if currentSlides.nonEmpty then
        val slide = currentSlides(currentSlideIndex)
        previewTitle.text = slide.title
        previewBody.text = slide.body
        slideCounter.text = s"Slide ${currentSlideIndex + 1} / ${currentSlides.length}"
        outputTitle.text = slide.title
        outputBody.text = slide.body
        audiencePreviewTitle.text = slide.title
        audiencePreviewBody.text = slide.body
        updateSectionHighlight()
      else
        previewTitle.text = "Preview"
        previewBody.text = ""
        slideCounter.text = "Slide 0 / 0"
        outputTitle.text = ""
        outputBody.text = ""
        audiencePreviewTitle.text = ""
        audiencePreviewBody.text = ""

    def buildSectionButtons(slides: Vector[DisplaySlide]): Unit =
      sectionButtonsBox.children.clear()
      sectionBtns = slides.zipWithIndex.map { (slide, idx) =>
        new Button(slide.title):
          onAction = _ =>
            currentSlideIndex = idx
            refreshCurrentSlide()
      }
      sectionBtns.foreach(btn => sectionButtonsBox.children.add(btn.delegate))

    def renderItem(index: Int): Unit =
      if index >= 0 && index < DemoData.serviceOrder.length then
        val item = DemoData.serviceOrder(index)
        currentSlides = toSlides(item)
        currentSlideIndex = 0
        item match
          case ServiceItem.SongItem(_) =>
            buildSectionButtons(currentSlides)
            sectionPickerBox.visible = true
            sectionPickerBox.managed = true
          case _ =>
            sectionButtonsBox.children.clear()
            sectionBtns = Vector.empty
            sectionPickerBox.visible = false
            sectionPickerBox.managed = false
        refreshCurrentSlide()

    def nextSlide(): Unit =
      if currentSlides.nonEmpty && currentSlideIndex < currentSlides.length - 1 then
        currentSlideIndex += 1
        refreshCurrentSlide()

    def previousSlide(): Unit =
      if currentSlides.nonEmpty && currentSlideIndex > 0 then
        currentSlideIndex -= 1
        refreshCurrentSlide()

    def ensureOutputStage(): Stage =
      outputStage match
        case Some(existing) => existing
        case None =>
          val stage = new Stage:
            title = "Audience Output"
            scene = new Scene(1280, 720):
              root = new BorderPane:
                style = "-fx-background-color: black; -fx-padding: 48px;"
                top = outputTitle
                center = outputBody
          stage.fullScreen = true
          stage.onCloseRequest = _ =>
            outputStage = None
          outputStage = Some(stage)
          stage

    def showOutput(): Unit =
      val stage = ensureOutputStage()
      if !stage.showing.value then
        stage.show()
      refreshCurrentSlide()

    def toggleOutputFullscreen(): Unit =
      outputStage.foreach(stage => stage.fullScreen = !stage.fullScreen.value)

    val previousBtn = new Button("Previous Slide"):
      onAction = _ => previousSlide()
    val nextBtn = new Button("Next Slide"):
      onAction = _ => nextSlide()
    val outputBtn = new Button("Show Output"):
      onAction = _ => showOutput()

    listView.selectionModel().selectedIndex.onChange { (_, _, idx) =>
      renderItem(idx.intValue)
    }

    if items.nonEmpty then
      listView.selectionModel().select(0)
      renderItem(0)

    stage = new JFXApp3.PrimaryStage:
      title = "Church Presenter"
      scene = new Scene(1100, 700):
        onKeyPressed = event =>
          event.code match
            case KeyCode.RIGHT | KeyCode.SPACE => nextSlide()
            case KeyCode.LEFT | KeyCode.BACK_SPACE => previousSlide()
            case KeyCode.F => toggleOutputFullscreen()
            case _ => ()
        root = new BorderPane:
          padding = Insets(12)
          left = new VBox:
            spacing = 8
            prefWidth = 320
            children = Seq(new Label("Service Order"), listView)
          center = new VBox:
            spacing = 8
            children = Seq(sectionPickerBox, previewTitle, slideCounter, previewBody, new Label("Audience Preview"), audiencePreviewPane)
          right = new VBox:
            spacing = 8
            prefWidth = 180
            children = Seq(
              new Label("Controls"),
              previousBtn,
              nextBtn,
              outputBtn
            )
