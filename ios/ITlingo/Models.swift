import Foundation

// Response and request shapes of the ITlingo backend (JSON). Field names match the Java records.

struct AuthResponse: Codable, Equatable {
    let token: String
    let userId: String
    let name: String
    let email: String
}

struct CourseView: Codable, Identifiable, Hashable {
    let slug: String
    let title: String
    let kind: String
    var id: String { slug }
}

struct TopicView: Codable, Identifiable, Hashable {
    let slug: String
    let title: String
    let description: String
    var id: String { slug }
}

struct TopicProgress: Codable {
    let slug: String
    let total: Int
    let correct: Int
}

struct Stats: Codable {
    let xp: Int
    let streakDays: Int
}

// Only the fields the app uses; the backend sends more.
struct QuestionView: Codable, Identifiable {
    let id: Int64
    let prompt: String
    let options: [String]?
    let type: String
    let audioText: String?
}

struct AnswerResult: Codable {
    let correct: Bool
    let correctIndex: Int
    let explanation: String
    let xpGained: Int
    let totalXp: Int
    let streakDays: Int
}

struct AnswerRequest: Encodable {
    let questionId: Int64
    let selectedIndex: Int
}

struct LoginRequest: Encodable {
    let email: String
    let password: String
}

struct RegisterRequest: Encodable {
    let name: String
    let email: String
    let password: String
}
