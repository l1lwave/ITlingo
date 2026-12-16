import SwiftUI

struct LoginView: View {
    @EnvironmentObject private var session: SessionStore

    @State private var isRegister = false
    @State private var name = ""
    @State private var email = ""
    @State private var password = ""
    @State private var busy = false
    @State private var errorText: String?

    var body: some View {
        NavigationStack {
            Form {
                Section {
                    Picker("", selection: $isRegister) {
                        Text(tr("Вход", "Sign in")).tag(false)
                        Text(tr("Регистрация", "Register")).tag(true)
                    }
                    .pickerStyle(.segmented)
                }

                Section {
                    if isRegister {
                        TextField(tr("Имя", "Name"), text: $name)
                            .textContentType(.name)
                    }
                    TextField("Email", text: $email)
                        .keyboardType(.emailAddress)
                        .textContentType(.emailAddress)
                        .textInputAutocapitalization(.never)
                        .autocorrectionDisabled()
                    SecureField(tr("Пароль", "Password"), text: $password)
                        // Password AutoFill bar blocks typing in the simulator; autofill is not needed for the first version.
                }

                Section(tr("Сервер", "Server")) {
                    TextField("http://localhost:8081", text: $session.serverURL)
                        .keyboardType(.URL)
                        .textInputAutocapitalization(.never)
                        .autocorrectionDisabled()
                }

                Section {
                    Button(action: submit) {
                        if busy {
                            ProgressView()
                        } else {
                            Text(isRegister ? tr("Создать аккаунт", "Create account") : tr("Войти", "Sign in"))
                                .frame(maxWidth: .infinity)
                        }
                    }
                    .disabled(busy || email.isEmpty || password.isEmpty || (isRegister && name.isEmpty))

                    if let errorText {
                        Text(errorText).foregroundStyle(.red)
                    }
                }
            }
            .navigationTitle("ITlingo")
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
