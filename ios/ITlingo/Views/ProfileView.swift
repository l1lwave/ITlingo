import SwiftUI

struct ProfileView: View {
    @EnvironmentObject private var session: SessionStore

    @State private var stats: Stats?
    @State private var errorText: String?

    var body: some View {
        NavigationStack {
            List {
                Section {
                    LabeledContent(tr("Имя", "Name"), value: session.auth?.name ?? "")
                    LabeledContent("Email", value: session.auth?.email ?? "")
                }

                Section(tr("Прогресс", "Progress")) {
                    LabeledContent("XP", value: stats.map { "\($0.xp)" } ?? "–")
                    LabeledContent(tr("Серия (дней)", "Streak (days)"), value: stats.map { "\($0.streakDays)" } ?? "–")
                }

                if let errorText {
                    Text(errorText).foregroundStyle(.red)
                }

                Section {
                    Button(tr("Выйти", "Sign out"), role: .destructive) {
                        session.signOut()
                    }
                }
            }
            .navigationTitle(tr("Профиль", "Profile"))
            .task { await load() }
            .refreshable { await load() }
        }
    }

    private func load() async {
        errorText = nil
        do {
            stats = try await session.api.get(Stats.self, "api/me/stats")
        } catch {
            errorText = error.localizedDescription
        }
    }
}
