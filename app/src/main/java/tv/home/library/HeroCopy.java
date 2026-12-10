package tv.home.library;

final class HeroCopy {
    final String title;
    final String meta;
    final String overview;
    final boolean showPosterRail;
    final boolean showOverview;
    final boolean chromeAtBottom;
    final boolean trailerTopClear;
    final boolean heavyScrim;
    final boolean topBarClockWifiSettings;
    final boolean weatherBesideClock;
    final boolean wifiBesideSettings;
    final boolean showChevrons;
    final boolean chevronsBesideTitle;
    final boolean usesLogoArt;
    final long autoAdvanceMs;

    HeroCopy(LibraryItem item) {
        this.title = item.displayName();
        this.meta = item.metaLine();
        this.overview = "";
        this.showPosterRail = false;
        this.showOverview = false;
        this.chromeAtBottom = true;
        this.trailerTopClear = true;
        this.heavyScrim = false;
        this.topBarClockWifiSettings = true;
        this.weatherBesideClock = true;
        this.wifiBesideSettings = true;
        this.showChevrons = true;
        this.chevronsBesideTitle = false;
        this.usesLogoArt = TitleArt.usesLogo();
        this.autoAdvanceMs = AdvanceTimer.DURATION_MS;
    }
}
