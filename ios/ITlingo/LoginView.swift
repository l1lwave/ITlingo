import SwiftUI
import SafariServices

// Login screen in the web style: the aurora hero with Byte, the email panel for sign-in or registration.
// Google sign-in is not in the iOS app: the web flow ends on the web page, which the app cannot receive.
struct LoginView: View {
    @EnvironmentObject private var session: SessionStore
    @ObservedObject private var localizer = Localizer.shared

    @State private var emailOpen = false
    @State private var isRegister = false
    @State private var name = ""
    @State private var email = ""
    @State private var password = ""
    @State private var busy = false
    @State private var errorText: String?
    @State private var showServer = false
    @State private var legalURL: URL?

    var body: some View {
        ZStack {
            AuroraBackground()
            ScrollView {
                VStack(spacing: 0) {
                    HStack {
                        Spacer()
                        languageSwitch
                    }
                    .padding(.top, 8)

                    if session.sessionExpired {
                        expiredNotice
                            .padding(.top, 24)
                    }
                    if !(emailOpen && isRegister) {
                        hero
                            .padding(.top, session.sessionExpired ? 20 : 36)
                    }
                    brand
                        .padding(.top, emailOpen && isRegister ? 36 : 12)

                    if emailOpen {
                        emailPanel
                            .padding(.top, 18)
                    } else {
                        optionsPanel
                            .padding(.top, 24)
                    }

                    if let errorText, !emailOpen {
                        Text(errorText)
                            .font(AppFont.inter(14, weight: .semibold))
                            .foregroundStyle(Palette.red)
                            .multilineTextAlignment(.center)
                            .padding(.top, 12)
                    }

                    legalLinks
                        .padding(.top, 20)
                    serverBlock
                        .padding(.top, 12)
                }
                .padding(.horizontal, 24)
                .padding(.bottom, 32)
                .animation(.easeOut(duration: 0.25), value: emailOpen)
            }
        }
        .sheet(item: Binding(get: { legalURL.map(LegalPage.init) }, set: { legalURL = $0?.url })) { page in
            SafariView(url: page.url).ignoresSafeArea()
        }
    }

    private var languageSwitch: some View {
        HStack(spacing: 4) {
            ForEach(AppLanguage.allCases, id: \.self) { option in
                Button {
                    localizer.lang = option
                } label: {
                    Text(option.rawValue.uppercased())
                        .font(AppFont.inter(13, weight: .heavy))
                        .foregroundStyle(localizer.lang == option ? Palette.tealInk : Palette.muted)
                        .frame(width: 44, height: 30)
                        .background(RoundedRectangle(cornerRadius: 9).fill(localizer.lang == option ? Palette.text : Color.clear))
                }
                .buttonStyle(.plain)
            }
        }
        .padding(3)
        .background(RoundedRectangle(cornerRadius: 12).fill(Color.white.opacity(0.08)))
    }

    // Why the login screen appeared. Stays until sign-in.
    private var expiredNotice: some View {
        Text(L("login.sessionExpired"))
            .font(AppFont.inter(15, weight: .semibold))
            .foregroundStyle(Palette.text)
            .multilineTextAlignment(.center)
            .padding(.horizontal, 16)
            .padding(.vertical, 10)
            .background(RoundedRectangle(cornerRadius: 14).fill(Palette.surface))
            .overlay(RoundedRectangle(cornerRadius: 14).stroke(Palette.line, lineWidth: 1))
    }

    private var hero: some View {
        VStack(spacing: 12) {
            ByteView(mood: emailOpen ? .happy : .wave, size: 150)
            Text(L(emailOpen ? "login.heroSignIn" : "login.heroLanding"))
                .font(AppFont.inter(16))
                .foregroundStyle(Palette.muted)
        }
    }

    private var brand: some View {
        HStack(spacing: 12) {
            Image("brand-mark")
                .resizable()
                .scaledToFit()
                .frame(width: 40, height: 40)
                .accessibilityHidden(true)
            Text("ITlingo")
                .font(AppFont.inter(32, weight: .heavy))
                .foregroundStyle(Palette.text)
            if emailOpen {
                Spacer()
                Button(L("login.back")) { emailOpen = false; errorText = nil }
                    .font(AppFont.inter(15, weight: .semibold))
                    .foregroundStyle(Palette.muted)
            }
        }
        .frame(maxWidth: .infinity, alignment: .leading)
    }

    private var optionsPanel: some View {
        VStack(spacing: 12) {
            Button {
                emailOpen = true
                isRegister = false
            } label: {
                HStack(spacing: 10) {
                    Image(systemName: "envelope")
                    Text(L("login.continueEmail"))
                    if session.lastLoginMethod == "email" {
                        Text(L("login.lastUsed"))
                            .font(AppFont.inter(11, weight: .heavy))
                            .foregroundStyle(Palette.teal)
                            .padding(.horizontal, 8)
                            .padding(.vertical, 3)
                            .background(Capsule().fill(Palette.teal.opacity(0.15)))
                    }
                }
            }
            .buttonStyle(Button3DStyle(tone: .ghost))
        }
    }

    private var emailPanel: some View {
        VStack(spacing: 14) {
            if isRegister {
                VStack(spacing: 8) {
                    ByteView(mood: .wave, size: 96)
                    Text(L("login.registerTitle"))
                        .font(AppFont.inter(20, weight: .heavy))
                        .foregroundStyle(Palette.text)
                    Text(L("login.registerLine"))
                        .font(AppFont.inter(14))
                        .foregroundStyle(Palette.muted)
                        .multilineTextAlignment(.center)
                }
                .padding(.bottom, 4)
                field(L("login.nameLabel"), text: $name)
            }
            field(L("login.emailLabel"), text: $email)
                .keyboardType(.emailAddress)
                .textContentType(.emailAddress)
                .textInputAutocapitalization(.never)
                .autocorrectionDisabled()
            field(L("login.passwordLabel"), text: $password, secure: true)
            if isRegister {
                Text(L("login.passwordHint", ["min": Self.passwordMin]))
                    .font(AppFont.inter(13))
                    .foregroundStyle(Palette.muted)
                    .frame(maxWidth: .infinity, alignment: .leading)
            }

            if let errorText {
                Text(errorText)
                    .font(AppFont.inter(14, weight: .semibold))
                    .foregroundStyle(Palette.red)
                    .multilineTextAlignment(.center)
            }

            Button(action: submit) {
                if busy {
                    ProgressView().tint(Palette.tealInk)
                } else {
                    Text(isRegister ? L("login.createAccount") : L("login.signIn"))
                }
            }
            .buttonStyle(Button3DStyle(tone: isRegister ? .teal : .ghost))
            .disabled(busy)

            Button(L(isRegister ? "login.toLogin" : "login.toRegister")) {
                isRegister.toggle()
                errorText = nil
            }
            .font(AppFont.inter(15, weight: .semibold))
            .foregroundStyle(Palette.blue)
        }
    }

    private func field(_ placeholder: String, text: Binding<String>, secure: Bool = false) -> some View {
        Group {
            if secure {
                SecureField(placeholder, text: text)
            } else {
                TextField(placeholder, text: text)
            }
        }
        .font(AppFont.inter(17))
        .foregroundStyle(Palette.text)
        .padding(.horizontal, 16)
        .frame(minHeight: 54)
        .background(RoundedRectangle(cornerRadius: Metrics.radius).fill(Palette.surface))
        .overlay(RoundedRectangle(cornerRadius: Metrics.radius).stroke(Palette.line, lineWidth: 2))
    }

    private var legalLinks: some View {
        HStack(spacing: 6) {
            Button(L("login.privacyPolicy")) { legalURL = session.api.pageURL("privacy") }
            Text("·")
            Button(L("login.termsOfUse")) { legalURL = session.api.pageURL("terms") }
        }
        .font(AppFont.inter(13))
        .foregroundStyle(Palette.muted)
    }

    // Server address, for running against a backend on another machine (not part of the web app).
    private var serverBlock: some View {
        VStack(spacing: 8) {
            Button("Server: \(session.serverURL)") { showServer.toggle() }
                .font(AppFont.inter(12))
                .foregroundStyle(Palette.muted)
            if showServer {
                field("http://localhost:8081", text: $session.serverURL)
                    .keyboardType(.URL)
                    .textInputAutocapitalization(.never)
                    .autocorrectionDisabled()
            }
        }
    }

    private static let emailMax = 255
    private static let passwordMin = 8
    private static let passwordMaxBytes = 72

    // Same limits as the backend (frontend/src/components/login/emailFormRules.ts).
    private func validationError() -> String? {
        let trimmedName = name.trimmingCharacters(in: .whitespaces)
        let trimmedEmail = email.trimmingCharacters(in: .whitespaces)
        if isRegister && (trimmedName.count < 2 || trimmedName.count > 100) {
            return L("login.errors.nameLength", ["min": 2, "max": 100])
        }
        if trimmedEmail.wholeMatch(of: /[^\s@]+@[^\s@]+\.[^\s@]+/) == nil {
            return L("login.errors.invalidEmail")
        }
        // The backend counts UTF-16 code units.
        if trimmedEmail.utf16.count > Self.emailMax {
            return L("login.errors.emailTooLong", ["max": Self.emailMax])
        }
        if password.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty {
            return L("login.errors.passwordEmpty")
        }
        // Signing in accepts any password: older accounts may have a shorter or longer one.
        guard isRegister else { return nil }
        if password.utf16.count < Self.passwordMin {
            return L("login.errors.passwordTooShort", ["min": Self.passwordMin])
        }
        if password.utf8.count > Self.passwordMaxBytes {
            return L("login.errors.passwordTooLong")
        }
        return nil
    }

    private func submit() {
        if let problem = validationError() {
            errorText = problem
            return
        }
        busy = true
        errorText = nil
        let trimmedName = name.trimmingCharacters(in: .whitespaces)
        let trimmedEmail = email.trimmingCharacters(in: .whitespaces)
        Task {
            do {
                if isRegister {
                    try await session.register(name: trimmedName, email: trimmedEmail, password: password)
                } else {
                    try await session.signIn(email: trimmedEmail, password: password)
                }
            } catch {
                errorText = Self.message(for: error)
            }
            busy = false
        }
    }

    // Maps a failed request to a fixed message, the same as errorMessage() on the web.
    static func message(for error: Error) -> String {
        if case let APIError.http(status, _) = error {
            switch status {
            case 401: return L("login.errors.wrongCredentials")
            case 409: return L("login.errors.emailTaken")
            case 429: return L("login.errors.tooMany")
            case 400: return L("login.errors.badInput")
            default: break
            }
        }
        return L("login.errors.network")
    }
}

// Identifiable wrapper so a legal page can drive a sheet.
struct LegalPage: Identifiable {
    let url: URL
    var id: URL { url }
}

// In-app browser for the privacy policy and terms (the server's own pages).
struct SafariView: UIViewControllerRepresentable {
    let url: URL

    func makeUIViewController(context: Context) -> SFSafariViewController {
        SFSafariViewController(url: url)
    }

    func updateUIViewController(_ uiViewController: SFSafariViewController, context: Context) {}
}
