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
    // Called with the rejected token each time the server refuses a request that carried one. It can be
    // called several times, and late for a token that is no longer in use.
    var onSessionRejected: (@MainActor (String) -> Void)?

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

    // Raw bytes of a public file on the server (for example a theory image). Sends the same ngrok header as
    // the JSON calls, so a free tunnel returns the file and not its warning page. No token is sent.
    func data(from url: URL) async throws -> Data {
        var request = URLRequest(url: url)
        request.httpMethod = "GET"
        request.timeoutInterval = 20
        request.setValue("image/*", forHTTPHeaderField: "Accept")
        request.setValue("true", forHTTPHeaderField: "ngrok-skip-browser-warning")
        let data: Data
        let response: URLResponse
        do {
            (data, response) = try await URLSession.shared.data(for: request)
        } catch {
            throw APIError.network
        }
        guard let http = response as? HTTPURLResponse else { throw APIError.network }
        guard (200..<300).contains(http.statusCode) else {
            throw APIError.http(status: http.statusCode, message: nil)
        }
        return data
    }

    private func makeRequest(_ path: String, method: String, query: [URLQueryItem], body: Data?) throws -> URLRequest {
        // The path may already hold percent-encoded segments (theory slugs), so it is resolved as a URL
        // reference. appendingPathComponent would encode the "%" a second time. The base is a server root.
        guard let resolved = URL(string: path, relativeTo: baseURL),
              var components = URLComponents(url: resolved, resolvingAgainstBaseURL: true) else {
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
            // The backend answers 403 (not 401) when the token is missing, invalid or expired; it has no
            // other 403. Network errors and 5xx never end the session.
            if http.statusCode == 401 || http.statusCode == 403,
               let header = request.value(forHTTPHeaderField: "Authorization"), header.hasPrefix("Bearer ") {
                await onSessionRejected?(String(header.dropFirst("Bearer ".count)))
            }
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
