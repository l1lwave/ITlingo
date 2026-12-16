import SwiftUI

// Profile in the web style: dark cards with the same rows as the web profile page.
struct ProfileView: View {
    @EnvironmentObject private var session: SessionStore

    @State private var stats: Stats?
    @State private var errorText: String?

    var body: some View {
        NavigationStack {
            ZStack {
                Palette.bg.ignoresSafeArea()
                ScrollView {
                    VStack(alignment: .leading, spacing: 18) {
                        Text(tr("Профиль", "Profile"))
                            .font(AppFont.inter(24, weight: .heavy))
                            .foregroundStyle(Palette.text)

                        VStack(spacing: 0) {
                            infoRow(tr("Имя", "Name"), session.auth?.name ?? "")
                            Divider().overlay(Palette.line)
                            infoRow("Email", session.auth?.email ?? "")
                        }
                        .card(padding: 0)

                        sectionTitle(tr("Прогресс", "Progress"))
                        VStack(spacing: 0) {
                            infoRow("XP", stats.map { "\($0.xp)" } ?? "–", valueColor: Palette.gold)
                            Divider().overlay(Palette.line)
                            infoRow(tr("Серия (дней)", "Streak (days)"), stats.map { "\($0.streakDays)" } ?? "–",
                                    valueColor: Palette.orange)
                        }
                        .card(padding: 0)

                        if let errorText {
                            Text(errorText)
                                .font(AppFont.inter(14, weight: .semibold))
                                .foregroundStyle(Palette.red)
                        }

                        Button(tr("Выйти", "Sign out")) {
                            session.signOut()
                        }
                        .buttonStyle(Button3DStyle(tone: .red))
                        .padding(.top, 8)
                    }
                    .padding(.horizontal, 20)
                    .padding(.top, 8)
                    .padding(.bottom, 32)
                }
                .refreshable { await load() }
            }
            .toolbar(.hidden, for: .navigationBar)
            .task { await load() }
        }
    }

    private func sectionTitle(_ text: String) -> some View {
        Text(text)
            .font(AppFont.inter(15, weight: .bold))
            .foregroundStyle(Palette.muted)
            .padding(.leading, 4)
    }

    private func infoRow(_ title: String, _ value: String, valueColor: Color = Palette.muted) -> some View {
        HStack {
            Text(title)
                .font(AppFont.inter(16, weight: .semibold))
                .foregroundStyle(Palette.text)
            Spacer(minLength: 12)
            Text(value)
                .font(AppFont.inter(16, weight: .bold))
                .foregroundStyle(valueColor)
                .lineLimit(1)
                .truncationMode(.middle)
        }
        .padding(.horizontal, 18)
        .frame(minHeight: 54)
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
