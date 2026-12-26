import Foundation
import Security
import Combine

// Courses load state, the same three states as the web CourseProvider.
enum CourseStatus: Equatable {
    case loading, ready, unavailable
}

// Keeps the signed-in user, stats, courses and the server address. The session (token included) is
// stored in the Keychain, never in UserDefaults or in files.
@MainActor
final class SessionStore: ObservableObject {
    static let defaultServer = "http://localhost:8081"
    private static let courseKey = "itlingo.course"
    private static let lastMethodKey = "itlingo.lastLoginMethod"

    @Published private(set) var auth: AuthResponse?
    // The last session was ended by the server, not by the user: the login screen says so.
    @Published private(set) var sessionExpired = false
    @Published private(set) var stats: Stats?
    @Published private(set) var courses: [CourseView] = []
    @Published private(set) var courseStatus: CourseStatus = .loading
    @Published private(set) var courseSlug: String?
    @Published var serverURL: String {
        didSet {
            UserDefaults.standard.set(serverURL, forKey: "serverURL")
            if let url = SessionStore.serverBaseURL(from: serverURL) { api.baseURL = url }
        }
    }

    let api: APIClient

    // Turns the address typed in the login screen into a base URL. A bare host gets a scheme:
    // http for localhost and IP addresses, https for names such as an ngrok domain.
    // Returns nil when the text is not a usable http(s) address, so the app never requests a relative URL.
    static func serverBaseURL(from text: String) -> URL? {
        var value = text.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !value.isEmpty else { return nil }
        if !value.contains("://") {
            let host = value.split(separator: ":").first.map(String.init) ?? value
            let isLocal = host == "localhost" || host.first?.isNumber == true
            value = (isLocal ? "http://" : "https://") + value
        }
        guard let url = URL(string: value),
              let scheme = url.scheme?.lowercased(), scheme == "http" || scheme == "https",
              url.host?.isEmpty == false else { return nil }
        return url
    }

    init() {
        let saved = UserDefaults.standard.string(forKey: "serverURL") ?? SessionStore.defaultServer
        serverURL = saved
        api = APIClient(baseURL: SessionStore.serverBaseURL(from: saved)
                        ?? SessionStore.serverBaseURL(from: SessionStore.defaultServer)!)
        courseSlug = UserDefaults.standard.string(forKey: SessionStore.courseKey)
        api.onSessionRejected = { [weak self] token in self?.endSession(rejectedToken: token) }
        if let data = Keychain.load(account: "session"),
           let saved = try? JSONDecoder().decode(AuthResponse.self, from: data) {
            api.token = saved.token
            auth = saved
            Task { await refreshStats() }
        }
    }

    // The course the screens work with: the stored one, else the first one. Nil unless courses are ready.
    var course: CourseView? {
        guard courseStatus == .ready else { return nil }
        return courses.first { $0.slug == courseSlug } ?? courses.first
    }

    // Course slug for topic and mistake requests; nil (all topics) when courses are unavailable.
    var scopeSlug: String? { course?.slug }

    var lastLoginMethod: String? { UserDefaults.standard.string(forKey: SessionStore.lastMethodKey) }

    func signIn(email: String, password: String) async throws {
        let response = try await api.post(AuthResponse.self, "api/auth/login",
                                          body: LoginRequest(email: email, password: password))
        UserDefaults.standard.set("email", forKey: SessionStore.lastMethodKey)
        store(response)
    }

    func register(name: String, email: String, password: String) async throws {
        let response = try await api.post(AuthResponse.self, "api/auth/register",
                                          body: RegisterRequest(name: name, email: email, password: password))
        UserDefaults.standard.set("email", forKey: SessionStore.lastMethodKey)
        store(response)
    }

    func signOut() {
        api.token = nil
        auth = nil
        stats = nil
        sessionExpired = false
        Keychain.delete(account: "session")
    }

    // The server refused a token. Only the session with that very token ends, so repeated calls change
    // nothing and a late answer for an old token does not touch a newer session.
    private func endSession(rejectedToken: String) {
        guard api.token == rejectedToken else { return }
        signOut()
        sessionExpired = true
    }

    // Loads the stats of the signed-in user. Returns nil when the request fails; the header keeps the last values.
    @discardableResult
    func refreshStats() async -> Stats? {
        guard api.token != nil else { return nil }
        do {
            let fresh = try await api.get(Stats.self, "api/me/stats")
            stats = fresh
            return fresh
        } catch {
            return nil
        }
    }

    // Loads the courses for the current interface language; keeps the chosen one if it still exists.
    func loadCourses() async {
        do {
            let items = try await api.get([CourseView].self, "api/courses", query: [langItem])
            courses = items
            courseStatus = items.isEmpty ? .unavailable : .ready
        } catch {
            courses = []
            courseStatus = .unavailable
        }
    }

    func chooseCourse(_ course: CourseView) {
        courseSlug = course.slug
        UserDefaults.standard.set(course.slug, forKey: SessionStore.courseKey)
    }

    var langItem: URLQueryItem { URLQueryItem(name: "lang", value: APIClient.lang) }

    private func store(_ response: AuthResponse) {
        api.token = response.token
        auth = response
        sessionExpired = false
        if let data = try? JSONEncoder().encode(response) {
            Keychain.save(data, account: "session")
        }
        Task { await refreshStats() }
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
