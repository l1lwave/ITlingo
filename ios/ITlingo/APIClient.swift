import Foundation

enum APIError: LocalizedError {
    case invalidURL
    case http(status: Int)
    case unexpectedResponse

    var errorDescription: String? {
        switch self {
        case .invalidURL: return tr("Неверный адрес сервера", "Invalid server address")
        case .http(let status): return tr("Ошибка сервера: \(status)", "Server error: \(status)")
        case .unexpectedResponse: return tr("Неожиданный ответ сервера", "Unexpected server response")
        }
    }
}

// Thin wrapper over URLSession for the ITlingo REST API. Paths are relative to the server root,
// for example "api/topics". The JWT, when set, goes in the Authorization header.
final class APIClient {
    var baseURL: URL
    var token: String?

    private let decoder = JSONDecoder()
    private let encoder = JSONEncoder()

    init(baseURL: URL) {
        self.baseURL = baseURL
    }

    func get<T: Decodable>(_ type: T.Type, _ path: String, query: [URLQueryItem] = []) async throws -> T {
        let request = try makeRequest(path, method: "GET", query: query, body: nil)
        return try await send(request, as: type)
    }

    func post<T: Decodable, B: Encodable>(_ type: T.Type, _ path: String, body: B) async throws -> T {
        let request = try makeRequest(path, method: "POST", query: [], body: try encoder.encode(body))
        return try await send(request, as: type)
    }

    private func makeRequest(_ path: String, method: String, query: [URLQueryItem], body: Data?) throws -> URLRequest {
        guard var components = URLComponents(url: baseURL.appendingPathComponent(path), resolvingAgainstBaseURL: false) else {
            throw APIError.invalidURL
        }
        if !query.isEmpty { components.queryItems = query }
        guard let url = components.url else { throw APIError.invalidURL }

        var request = URLRequest(url: url)
        request.httpMethod = method
        request.setValue("application/json", forHTTPHeaderField: "Accept")
        if let body {
            request.setValue("application/json", forHTTPHeaderField: "Content-Type")
            request.httpBody = body
        }
        if let token {
            request.setValue("Bearer \(token)", forHTTPHeaderField: "Authorization")
        }
        return request
    }

    private func send<T: Decodable>(_ request: URLRequest, as type: T.Type) async throws -> T {
        let (data, response) = try await URLSession.shared.data(for: request)
        guard let http = response as? HTTPURLResponse else { throw APIError.unexpectedResponse }
        guard (200..<300).contains(http.statusCode) else { throw APIError.http(status: http.statusCode) }
        do {
            return try decoder.decode(T.self, from: data)
        } catch {
            throw APIError.unexpectedResponse
        }
    }
}

// Picks the content language the same way the web app does: Russian if the device prefers it, else English.
var contentLanguage: String {
    Locale.preferredLanguages.first?.hasPrefix("ru") == true ? "ru" : "en"
}

// Chooses the Russian or English text by the device language.
func tr(_ ru: String, _ en: String) -> String {
    contentLanguage == "ru" ? ru : en
}
