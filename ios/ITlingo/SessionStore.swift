import Foundation
import Security

// Keeps the signed-in user and the server address. The session (token included) is stored in the
// Keychain, never in UserDefaults or in files.
@MainActor
final class SessionStore: ObservableObject {
    static let defaultServer = "http://localhost:8081"

    @Published private(set) var auth: AuthResponse?
    @Published var serverURL: String {
        didSet {
            UserDefaults.standard.set(serverURL, forKey: "serverURL")
            if let url = URL(string: serverURL) { api.baseURL = url }
        }
    }

    let api: APIClient

    init() {
        let saved = UserDefaults.standard.string(forKey: "serverURL") ?? SessionStore.defaultServer
        serverURL = saved
        api = APIClient(baseURL: URL(string: saved) ?? URL(string: SessionStore.defaultServer)!)
        if let data = Keychain.load(account: "session"),
           let saved = try? JSONDecoder().decode(AuthResponse.self, from: data) {
            api.token = saved.token
            auth = saved
        }
    }

    func signIn(email: String, password: String) async throws {
        let response: AuthResponse = try await api.post(AuthResponse.self, "api/auth/login",
                                                        body: LoginRequest(email: email, password: password))
        store(response)
    }

    func register(name: String, email: String, password: String) async throws {
        let response: AuthResponse = try await api.post(AuthResponse.self, "api/auth/register",
                                                        body: RegisterRequest(name: name, email: email, password: password))
        store(response)
    }

    func signOut() {
        api.token = nil
        auth = nil
        Keychain.delete(account: "session")
    }

    private func store(_ response: AuthResponse) {
        api.token = response.token
        auth = response
        if let data = try? JSONEncoder().encode(response) {
            Keychain.save(data, account: "session")
        }
    }
}

enum Keychain {
    private static let service = "com.itlingo.app"

    static func save(_ data: Data, account: String) {
        let query: [String: Any] = [
            kSecClass as String: kSecClassGenericPassword,
            kSecAttrService as String: service,
            kSecAttrAccount as String: account,
        ]
        SecItemDelete(query as CFDictionary)
        var add = query
        add[kSecValueData as String] = data
        add[kSecAttrAccessible as String] = kSecAttrAccessibleAfterFirstUnlockThisDeviceOnly
        SecItemAdd(add as CFDictionary, nil)
    }

    static func load(account: String) -> Data? {
        let query: [String: Any] = [
            kSecClass as String: kSecClassGenericPassword,
            kSecAttrService as String: service,
            kSecAttrAccount as String: account,
            kSecReturnData as String: true,
            kSecMatchLimit as String: kSecMatchLimitOne,
        ]
        var result: AnyObject?
        guard SecItemCopyMatching(query as CFDictionary, &result) == errSecSuccess else { return nil }
        return result as? Data
    }

    static func delete(account: String) {
        let query: [String: Any] = [
            kSecClass as String: kSecClassGenericPassword,
            kSecAttrService as String: service,
            kSecAttrAccount as String: account,
        ]
        SecItemDelete(query as CFDictionary)
    }
}
