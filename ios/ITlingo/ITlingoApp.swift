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

// Shows the login screen until a user is signed in, then the main tabs.
struct RootView: View {
    @EnvironmentObject private var session: SessionStore

    var body: some View {
        if session.auth == nil {
            LoginView()
        } else {
            MainTabView()
        }
    }
}

struct MainTabView: View {
    var body: some View {
        TabView {
            TopicsView()
                .tabItem { Label(tr("Темы", "Topics"), systemImage: "book.fill") }
            ProfileView()
                .tabItem { Label(tr("Профиль", "Profile"), systemImage: "person.fill") }
        }
        .toolbarBackground(Palette.surface, for: .tabBar)
        .toolbarBackground(.visible, for: .tabBar)
    }
}
