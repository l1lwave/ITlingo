import SwiftUI

// Design tokens copied from frontend/src/index.css (the dark app style, ADR 0004).
// Keep the values in sync with the web palette.
enum Palette {
    static let bg = Color(hex: 0x0E151B)
    static let surface = Color(hex: 0x17212A)
    static let surface2 = Color(hex: 0x1F2B35)
    static let line = Color(hex: 0x2A3843)
    static let text = Color(hex: 0xF1F5F9)
    static let muted = Color(hex: 0x8796A4)

    static let teal = Color(hex: 0x14D3A0)
    static let tealDark = Color(hex: 0x0A9C75)
    static let tealInk = Color(hex: 0x052A20)
    static let blue = Color(hex: 0x2FB3FF)
    static let blueDark = Color(hex: 0x1680C2)
    static let orange = Color(hex: 0xFF9A1F)
    static let gold = Color(hex: 0xFFCB3D)
    static let red = Color(hex: 0xFF5A5F)
    static let redDark = Color(hex: 0xC8343A)
    static let redInk = Color(hex: 0x2B0507)
    static let redBg = Color(hex: 0x2A1C20)
    static let greenBg = Color(hex: 0x15302A)
}

enum Metrics {
    static let radius: CGFloat = 16
}

extension Color {
    init(hex: UInt32) {
        self.init(
            red: Double((hex >> 16) & 0xFF) / 255,
            green: Double((hex >> 8) & 0xFF) / 255,
            blue: Double(hex & 0xFF) / 255
        )
    }
}

// Inter, the font of the web app. The weights come from the bundled TTF files (see project.yml).
enum AppFont {
    static func inter(_ size: CGFloat, weight: Font.Weight = .regular) -> Font {
        .custom(postScriptName(weight), size: size)
    }

    private static func postScriptName(_ weight: Font.Weight) -> String {
        switch weight {
        case .heavy, .black: return "Inter-ExtraBold"
        case .bold: return "Inter-Bold"
        case .semibold: return "Inter-SemiBold"
        default: return "Inter-Regular"
        }
    }
}
