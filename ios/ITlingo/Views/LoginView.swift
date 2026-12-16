import SwiftUI

// Login screen in the web style: aurora hero with Byte, then the email sign-in or registration form.
// Google sign-in is not in the iOS app yet (it needs a separate OAuth flow).
struct LoginView: View {
    @EnvironmentObject private var session: SessionStore

    @State private var showForm = false
    @State private var isRegister = false
    @State private var name = ""
    @State private var email = ""
    @State private var password = ""
    @State private var busy = false
    @State private var errorText: String?
    @State private var showServer = false

    var body: some View {
        ZStack {
            AuroraBackground()
            ScrollView {
                VStack(spacing: 18) {
                    hero
                    if showForm {
                        form
                            .transition(.move(edge: .bottom).combined(with: .opacity))
                    } else {
                        actions
                    }
                    serverBlock
                }
                .padding(.horizontal, 24)
                .padding(.top, 60)
                .padding(.bottom, 32)
                .animation(.easeOut(duration: 0.25), value: showForm)
            }
        }
    }

    private var hero: some View {
        VStack(spacing: 14) {
            ByteView(mood: .happy, size: 150)
            Text(tr("Войдите, чтобы продолжить", "Sign in to keep learning"))
                .font(AppFont.inter(15))
                .foregroundStyle(Palette.muted)
            HStack(spacing: 10) {
                Image("brand-mark")
                    .resizable()
                    .scaledToFit()
                    .frame(width: 34, height: 34)
                    .accessibilityHidden(true)
                Text("ITlingo")
                    .font(AppFont.inter(30, weight: .heavy))
                    .foregroundStyle(Palette.text)
            }
            .padding(.top, 6)
        }
        .frame(maxWidth: .infinity)
        .padding(.bottom, 16)
    }

    private var actions: some View {
        VStack(spacing: 12) {
            Button(tr("Продолжить по email", "Continue with email")) {
                showForm = true
            }
            .buttonStyle(Button3DStyle(tone: .ghost))
        }
    }

    private var form: some View {
        VStack(spacing: 14) {
            modeSwitch

            if isRegister {
                field(tr("Имя", "Name"), text: $name)
                    .textContentType(.name)
            }
            field("Email", text: $email)
                .keyboardType(.emailAddress)
                .textContentType(.emailAddress)
                .textInputAutocapitalization(.never)
                .autocorrectionDisabled()
            field(tr("Пароль", "Password"), text: $password, secure: true)

            Button(action: submit) {
                if busy {
                    ProgressView().tint(Palette.tealInk)
                } else {
                    Text(isRegister ? tr("Создать аккаунт", "Create account") : tr("Войти", "Sign in"))
                }
            }
            .buttonStyle(Button3DStyle(tone: .teal))
            .disabled(busy || email.isEmpty || password.isEmpty || (isRegister && name.isEmpty))

            if let errorText {
                Text(errorText)
                    .font(AppFont.inter(14, weight: .semibold))
                    .foregroundStyle(Palette.red)
                    .multilineTextAlignment(.center)
            }

            Button(tr("Назад", "Back")) {
                showForm = false
                errorText = nil
            }
            .font(AppFont.inter(15, weight: .semibold))
            .foregroundStyle(Palette.muted)
        }
    }

    private var modeSwitch: some View {
        HStack(spacing: 6) {
            modeButton(tr("Вход", "Sign in"), selected: !isRegister) { isRegister = false }
            modeButton(tr("Регистрация", "Register"), selected: isRegister) { isRegister = true }
        }
        .padding(6)
        .background(RoundedRectangle(cornerRadius: Metrics.radius).fill(Palette.surface))
        .overlay(RoundedRectangle(cornerRadius: Metrics.radius).stroke(Palette.line, lineWidth: 2))
    }

    private func modeButton(_ title: String, selected: Bool, action: @escaping () -> Void) -> some View {
        Button(action: action) {
            Text(title)
                .font(AppFont.inter(16, weight: .bold))
                .foregroundStyle(selected ? Palette.tealInk : Palette.muted)
                .frame(maxWidth: .infinity, minHeight: 44)
                .background(
                    RoundedRectangle(cornerRadius: 12)
                        .fill(selected ? Palette.teal : Color.clear)
                )
        }
        .buttonStyle(.plain)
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

    private var serverBlock: some View {
        VStack(spacing: 8) {
            Button {
                showServer.toggle()
            } label: {
                Text(tr("Сервер: \(session.serverURL)", "Server: \(session.serverURL)"))
                    .font(AppFont.inter(13))
                    .foregroundStyle(Palette.muted)
            }
            if showServer {
                field("http://localhost:8081", text: $session.serverURL)
                    .keyboardType(.URL)
                    .textInputAutocapitalization(.never)
                    .autocorrectionDisabled()
            }
        }
    }

    private func submit() {
        busy = true
        errorText = nil
        Task {
            do {
                if isRegister {
                    try await session.register(name: name, email: email, password: password)
                } else {
                    try await session.signIn(email: email, password: password)
                }
            } catch {
                errorText = error.localizedDescription
            }
            busy = false
        }
    }
}

// Dark background with soft green, blue and violet glows, like the web login hero.
struct AuroraBackground: View {
    var body: some View {
        ZStack {
            Color(hex: 0x05070D)
            RadialGradient(colors: [Color(hex: 0x1E8F5E).opacity(0.55), .clear],
                           center: UnitPoint(x: 0.25, y: 0.0), startRadius: 0, endRadius: 360)
            RadialGradient(colors: [Color(hex: 0x2A6FA8).opacity(0.45), .clear],
                           center: UnitPoint(x: 0.85, y: 0.05), startRadius: 0, endRadius: 320)
            RadialGradient(colors: [Color(hex: 0x4B2A7A).opacity(0.5), .clear],
                           center: UnitPoint(x: 0.5, y: 0.35), startRadius: 0, endRadius: 380)
        }
        .ignoresSafeArea()
    }
}
