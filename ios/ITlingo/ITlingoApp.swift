import SwiftUI

@main
struct ITlingoApp: App {
    @StateObject private var session = SessionStore()

    var body: some Scene {
        WindowGroup {
            RootView()
                .environmentObject(session)
                .preferredColorScheme(.dark)
                .tint(Palette.teal)
        }
    }
}

// Login until a user is signed in, then the three tabs. Switching the interface language rebuilds the
// tree, so every screen reads its texts again (the web app re-renders the same way).
struct RootView: View {
    @EnvironmentObject private var session: SessionStore
    @ObservedObject private var localizer = Localizer.shared

    var body: some View {
        Group {
            if session.auth == nil {
                LoginView()
            } else {
                MainTabView()
            }
        }
        .id(localizer.lang)
    }
}

struct MainTabView: View {
    var body: some View {
        TabView {
            TopicsTab()
                .tabItem { Label(L("nav.path"), systemImage: "house.fill") }
            PracticeTab()
                .tabItem { Label(L("nav.practice"), systemImage: "target") }
            TheoryTab()
                .tabItem { Label(L("nav.theory"), systemImage: "book.fill") }
            ProfileView()
                .tabItem { Label(L("nav.profile"), systemImage: "person.fill") }
        }
        .toolbarBackground(Palette.surface, for: .tabBar)
        .toolbarBackground(.visible, for: .tabBar)
    }
}
