package churchpresenter

object DemoData:
  val song: Song =
    Song(
      id = "song-1",
      title = "Amazing Grace",
      key = Some("G"),
      sections = Vector(
        SongSection(
          SongSectionType.Verse,
          "Verse 1",
          "Amazing grace how sweet the sound\nThat saved a wretch like me"
        ),
        SongSection(
          SongSectionType.Chorus,
          "Chorus",
          "I once was lost, but now am found\nWas blind, but now I see"
        )
      )
    )

  val scripture: Scripture =
    Scripture(
      id = "scripture-1",
      reference = "Psalm 23:1-2",
      translation = "NIV",
      verses = Vector(
        "The Lord is my shepherd, I lack nothing.",
        "He makes me lie down in green pastures..."
      )
    )

  val customSlide: PresentationSlide =
    PresentationSlide(
      id = "slide-1",
      title = "Welcome",
      body = "Welcome to service\nWe are glad you are here"
    )

  val serviceOrder: Vector[ServiceItem] =
    Vector(
      ServiceItem.SongItem(song),
      ServiceItem.ScriptureItem(scripture),
      ServiceItem.SlideItem(customSlide)
    )
