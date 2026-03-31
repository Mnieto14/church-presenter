package churchpresenter

enum SongSectionType:
  case Verse, Chorus, Bridge, Outro

final case class SongSection(kind: SongSectionType, title: String, text: String)

final case class Song(
  id: String,
  title: String,
  key: Option[String] = None,
  bpm: Option[Int] = None,
  sections: Vector[SongSection] = Vector.empty
)

final case class Scripture(
  id: String,
  reference: String,
  translation: String,
  verses: Vector[String]
)

final case class PresentationSlide(
  id: String,
  title: String,
  body: String
)

enum ServiceItem:
  case SongItem(song: Song)
  case ScriptureItem(scripture: Scripture)
  case SlideItem(slide: PresentationSlide)
