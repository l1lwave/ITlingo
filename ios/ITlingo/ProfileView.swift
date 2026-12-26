import SwiftUI

// Profile tab: who is signed in, streak and XP, the interface language, and log out (as on the web).
struct ProfileView: View {
    @EnvironmentObject private var session: SessionStore
    @ObservedObject private var localizer = Localizer.shared

    var body: some View {
        ZStack {
            Palette.bg.ignoresSafeArea()
            VStack(spacing: 0) {
                TopStatsBar()
                ScrollView {
                    VStack(alignment: .leading, spacing: 18) {
                        Text(L("profile.title"))
                            .font(AppFont.inter(24, weight: .heavy))
                            .foregroundStyle(Palette.text)

                        HStack(spacing: 16) {
                            ByteView(mood: .wave, size: 112)
                            VStack(alignment: .leading, spacing: 4) {
                                Text(session.auth?.name ?? "")
                                    .font(AppFont.inter(20, weight: .heavy))
                                    .foregroundStyle(Palette.text)
                                Text(session.auth?.email ?? "")
                                    .font(AppFont.inter(14))
                                    .foregroundStyle(Palette.muted)
                                    .lineLimit(1)
                                    .truncationMode(.middle)
                            }
                            Spacer(minLength: 0)
                        }

                        HStack(spacing: 10) {
                            statBox(L("profile.streak"), session.stats.map { "\($0.streakDays)" } ?? "–",
                                    "flame.fill", Palette.orange)
                            statBox(L("profile.xp"), session.stats.map { "\($0.xp) XP" } ?? "–",
                                    "bolt.fill", Palette.gold)
                        }

                        HStack {
                            Text(L("profile.language"))
                                .font(AppFont.inter(16, weight: .semibold))
                                .foregroundStyle(Palette.text)
                            Spacer()
                            languagePicker
                        }
                        .padding(.horizontal, 18)
                        .frame(minHeight: 56)
                        .card(padding: 0)

                        Button(L("app.logout")) { session.signOut() }
                            .buttonStyle(Button3DStyle(tone: .ghost))
                            .padding(.top, 8)
                    }
                    .padding(.horizontal, 20)
                    .padding(.top, 8)
                    .padding(.bottom, 32)
                }
            }
        }
        .toolbar(.hidden, for: .navigationBar)
    }

    private var languagePicker: some View {
        HStack(spacing: 4) {
            ForEach(AppLanguage.allCases, id: \.self) { option in
                Button {
                    localizer.lang = option
                } label: {
                    Text(option.rawValue.uppercased())
                        .font(AppFont.inter(14, weight: .heavy))
                        .foregroundStyle(localizer.lang == option ? Palette.tealInk : Palette.muted)
                        .frame(width: 48, height: 34)
                        .background(RoundedRectangle(cornerRadius: 10).fill(localizer.lang == option ? Palette.teal : Color.clear))
                }
                .buttonStyle(.plain)
            }
        }
        .padding(3)
        .background(RoundedRectangle(cornerRadius: 12).fill(Palette.surface2))
    }

    private func statBox(_ label: String, _ value: String, _ icon: String, _ tint: Color) -> some View {
        VStack(alignment: .leading, spacing: 6) {
            Text(label)
                .font(AppFont.inter(13, weight: .semibold))
                .foregroundStyle(Palette.muted)
            HStack(spacing: 6) {
                Image(systemName: icon)
                Text(value)
            }
            .font(AppFont.inter(20, weight: .heavy))
            .foregroundStyle(tint)
        }
        .padding(16)
        .frame(maxWidth: .infinity, alignment: .leading)
        .card(padding: 0)
    }
}
