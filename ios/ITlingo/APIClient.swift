import Foundation

// Failures of the ITlingo REST API. The UI maps them to texts through L(...).
enum APIError: Error {
    case http(status: Int, message: String?)
    case network
    case decoding
    case invalidURL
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

    // Interface language sent with content requests, the same as the web app (lang=ru|en).
    static var lang: String { Localizer.shared.lang.rawValue }

    func get<T: Decodable>(_ type: T.Type, _ path: String, query: [URLQueryItem] = []) async throws -> T {
        let request = try makeRequest(path, method: "GET", query: query, body: nil)
        return try await send(request, as: type)
    }

    func post<T: Decodable, B: Encodable>(_ type: T.Type, _ path: String, query: [URLQueryItem] = [], body: B) async throws -> T {
        let request = try makeRequest(path, method: "POST", query: query, body: try encoder.encode(body))
        return try await send(request, as: type)
    }

    // Full URL of a page on the server (for example the privacy policy), or nil for a bad address.
    func pageURL(_ path: String) -> URL? {
        URL(string: path, relativeTo: baseURL)?.absoluteURL
    }

    private func makeRequest(_ path: String, method: String, query: [URLQueryItem], body: Data?) throws -> URLRequest {
        guard var components = URLComponents(url: baseURL.appendingPathComponent(path), resolvingAgainstBaseURL: false) else {
            throw APIError.invalidURL
        }
        if !query.isEmpty { components.queryItems = query }
        guard let url = components.url else { throw APIError.invalidURL }

        var request = URLRequest(url: url)
        request.httpMethod = method
        request.timeoutInterval = 20
        request.setValue("application/json", forHTTPHeaderField: "Accept")
        // Skips the ngrok interstitial page on free tunnels, so the API always answers with JSON.
        request.setValue("true", forHTTPHeaderField: "ngrok-skip-browser-warning")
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
        let data: Data
        let response: URLResponse
        do {
            (data, response) = try await URLSession.shared.data(for: request)
        } catch {
            throw APIError.network
        }
        guard let http = response as? HTTPURLResponse else { throw APIError.network }
        guard (200..<300).contains(http.statusCode) else {
            let message = (try? JSONSerialization.jsonObject(with: data) as? [String: Any])?["error"] as? String
            throw APIError.http(status: http.statusCode, message: message)
        }
        do {
            return try decoder.decode(T.self, from: data)
        } catch {
            throw APIError.decoding
        }
    }
}
