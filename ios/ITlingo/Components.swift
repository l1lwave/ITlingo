import SwiftUI

// 3D button from the web app: a coloured face with a darker "step" underneath that the press pushes down.
struct Button3DStyle: ButtonStyle {
    enum Tone { case teal, red, ghost }
    var tone: Tone = .teal

    @Environment(\.isEnabled) private var isEnabled

    func makeBody(configuration: Configuration) -> some View {
        let pressed = configuration.isPressed && isEnabled
        let colors = colors(enabled: isEnabled)
        return configuration.label
            .font(AppFont.inter(17, weight: .bold))
            .foregroundStyle(colors.ink)
            .frame(maxWidth: .infinity, minHeight: 52)
            .background(
                ZStack {
                    RoundedRectangle(cornerRadius: Metrics.radius)
                        .fill(colors.step)
                        .offset(y: pressed ? 2 : 5)
                    RoundedRectangle(cornerRadius: Metrics.radius)
                        .fill(colors.face)
                        .offset(y: pressed ? 3 : 0)
                }
            )
            .offset(y: pressed ? 3 : 0)
            .padding(.bottom, 5)
    }

    private func colors(enabled: Bool) -> (face: Color, step: Color, ink: Color) {
        if !enabled { return (Palette.surface2, Palette.line, Palette.muted) }
        switch tone {
        case .teal: return (Palette.teal, Palette.tealDark, Palette.tealInk)
        case .red: return (Palette.red, Palette.redDark, Palette.redInk)
        case .ghost: return (Palette.surface, Palette.line, Palette.text)
        }
    }
}

// Card with the inset border and the thin bottom step used across the web app.
struct CardStyle: ViewModifier {
    var padding: CGFloat = 16

    func body(content: Content) -> some View {
        content
            .padding(padding)
            .background(
                RoundedRectangle(cornerRadius: Metrics.radius)
                    .fill(Palette.surface)
                    .shadow(color: Palette.line, radius: 0, x: 0, y: 4)
            )
            .overlay(
                RoundedRectangle(cornerRadius: Metrics.radius)
                    .stroke(Palette.line, lineWidth: 2)
            )
    }
}

extension View {
    func card(padding: CGFloat = 16) -> some View {
        modifier(CardStyle(padding: padding))
    }
}

// Streak and XP shown at the top of the main screens (TopStats on the web).
struct StatChip: View {
    let systemImage: String
    let value: String
    let tint: Color

    var body: some View {
        HStack(spacing: 6) {
            Image(systemName: systemImage)
            Text(value)
        }
        .font(AppFont.inter(17, weight: .heavy))
        .foregroundStyle(tint)
    }
}

// Byte, the mascot. Assets are the web component's drawing exported as vector SVG.
struct ByteView: View {
    enum Mood: String { case happy, joy, cool, oops }
    var mood: Mood = .happy
    var size: CGFloat = 120

    var body: some View {
        Image("byte-\(mood.rawValue)")
            .resizable()
            .scaledToFit()
            .frame(width: size, height: size)
            .accessibilityHidden(true)
    }
}

// Flame behind the streak number, as on the web streak screen.
struct FlameView: View {
    var width: CGFloat = 160

    var body: some View {
        Image("flame")
            .resizable()
            .scaledToFit()
            .frame(width: width, height: width * 1.2)
            .accessibilityHidden(true)
    }
}

// Circle node of the learning path. Done and current nodes are teal, new ones are grey.
struct PathNode: View {
    enum State { case done, current, new }
    let number: Int
    let state: State

    var body: some View {
        let face = state == .new ? Palette.surface2 : Palette.teal
        let step = state == .new ? Palette.line : Palette.tealDark
        let ink = state == .new ? Palette.muted : Palette.tealInk
        Text("\(number)")
            .font(AppFont.inter(22, weight: .heavy))
            .foregroundStyle(ink)
            .frame(width: 74, height: 74)
            .background(
                ZStack {
                    Circle().fill(step).offset(y: 7)
                    Circle().fill(face)
                }
            )
            .padding(.bottom, 7)
    }
}

// Horizontal offsets of the zigzag, the same sequence as TopicsPage on the web.
enum PathLayout {
    static let offsets: [CGFloat] = [0, 56, 80, 40, -40, -72, -40]

    static func offset(for index: Int) -> CGFloat {
        offsets[index % offsets.count]
    }
}
