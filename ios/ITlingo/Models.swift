import Foundation

// Response and request shapes of the ITlingo backend (JSON). Field names match the Java records and
// frontend/src/api.ts.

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

struct Stats: Codable, Equatable {
    let xp: Int
    let streakDays: Int
}

struct Flashcard: Codable, Identifiable, Hashable {
    let slug: String
    let term: String
    let meaning: String
    let example: String
    var id: String { slug }
}

// Question as sent to the client. Only the fields that apply to its type are filled; the backend
// never sends the correct answer. Mistakes also carry topicSlug.
struct QuestionView: Codable, Identifiable, Hashable {
    let id: Int64
    let prompt: String
    let options: [String]?
    let type: String?
    let direction: String?
    let audioText: String?
    let bank: [String]?
    let left: [String]?
    let right: [String]?
    let topicSlug: String?

    // Missing or null type means CHOICE (older backends, ADR 0007).
    var kind: String { type ?? "CHOICE" }
    var translationDirection: String { direction ?? "RU_EN" }
}

struct AnswerResult: Codable, Equatable {
    let correct: Bool
    let correctIndex: Int
    let explanation: String
    let xpGained: Int
    let totalXp: Int
    let streakDays: Int
    // Text and MATCH answers: score 0-100, and the closest accepted answer. Null for CHOICE and LISTEN.
    let score: Int?
    let expected: String?
    let articleOnly: Bool?

    var isArticleOnly: Bool { articleOnly == true }
}

// Request bodies of POST /api/answers: one shape per answer kind (the backend reads the field that is set).
struct OptionAnswerRequest: Encodable {
    let questionId: Int64
    let selectedIndex: Int
}

struct TextAnswerRequest: Encodable {
    let questionId: Int64
    let text: String
}

struct PairsAnswerRequest: Encodable {
    let questionId: Int64
    let pairs: [[Int]]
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
