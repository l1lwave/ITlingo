import SwiftUI

// 3D button from the web app: a coloured face with a darker step underneath that the press pushes down.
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

// Streak or XP value in the top bar.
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

// Byte, the mascot. Assets are the web component's drawing exported as vector SVG (Assets.xcassets).
struct ByteView: View {
    enum Mood: String { case happy, wave, joy, cool, oops }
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

// Flame behind the streak number and in the lesson header.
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

// Round node of the learning path: teal when done or current, grey when new. The current node
// has a progress ring (the share of correct answers), as on the web.
struct PathNode: View {
    enum State { case done, started, new, current }
    let state: State
    var percent: Double = 0
    let content: AnyView

    init(state: State, percent: Double = 0, @ViewBuilder content: () -> some View) {
        self.state = state
        self.percent = percent
        self.content = AnyView(content())
    }

    var body: some View {
        let teal = state != .new
        let face = teal ? Palette.teal : Palette.surface2
        let step = teal ? Palette.tealDark : Palette.line
        let ink = teal ? Palette.tealInk : Palette.muted
        ZStack {
            Circle().fill(step).offset(y: 7)
            Circle().fill(face)
            content
                .foregroundStyle(ink)
            if state == .current {
                Circle()
                    .trim(from: 0, to: CGFloat(percent / 100))
                    .stroke(Palette.blue, style: StrokeStyle(lineWidth: 4, lineCap: .round))
                    .rotationEffect(.degrees(-90))
                    .padding(-6)
            }
        }
        .frame(width: 74, height: 74)
        .padding(.bottom, 7)
    }
}

// Two-letter monogram of a course (the web CourseBadge): known courses have fixed letters and colours.
struct CourseBadge: View {
    let course: CourseView?

    var body: some View {
        let known = course.flatMap { Self.known[$0.slug] }
        let text = course.map { known?.text ?? String($0.title.prefix(2)).uppercased() } ?? "–"
        Text(text)
            .font(AppFont.inter(13, weight: .heavy))
            .foregroundStyle(Palette.text)
            .frame(width: 36, height: 36)
            .background(RoundedRectangle(cornerRadius: 11).fill(known?.color ?? Palette.teal.opacity(0.35)))
            .accessibilityHidden(true)
    }

    private static let known: [String: (text: String, color: Color)] = [
        "java": ("Jv", Color(hex: 0xE76F00)),
        "python": ("Py", Color(hex: 0x3572A5)),
        "javascript": ("JS", Color(hex: 0xC9A800)),
        "english-it": ("EN", Color(hex: 0x1E8F5E)),
    ]
}

// Lays children out in rows that wrap, like CSS flex-wrap. Used for word tiles and tappable words.
struct FlowLayout: Layout {
    var spacing: CGFloat = 8

    func sizeThatFits(proposal: ProposedViewSize, subviews: Subviews, cache: inout ()) -> CGSize {
        let maxWidth = proposal.width ?? .infinity
        var x: CGFloat = 0, y: CGFloat = 0, rowHeight: CGFloat = 0, width: CGFloat = 0
        for view in subviews {
            let size = view.sizeThatFits(.unspecified)
            if x + size.width > maxWidth && x > 0 {
                x = 0
                y += rowHeight + spacing
                rowHeight = 0
            }
            x += size.width + spacing
            rowHeight = max(rowHeight, size.height)
            width = max(width, x - spacing)
        }
        return CGSize(width: width, height: y + rowHeight)
    }

    func placeSubviews(in bounds: CGRect, proposal: ProposedViewSize, subviews: Subviews, cache: inout ()) {
        var x = bounds.minX, y = bounds.minY, rowHeight: CGFloat = 0
        for view in subviews {
            let size = view.sizeThatFits(.unspecified)
            if x + size.width > bounds.maxX && x > bounds.minX {
                x = bounds.minX
                y += rowHeight + spacing
                rowHeight = 0
            }
            view.place(at: CGPoint(x: x, y: y), proposal: ProposedViewSize(size))
            x += size.width + spacing
            rowHeight = max(rowHeight, size.height)
        }
    }
}

// Dark background with soft green, blue and violet glows, as on the web login screen.
struct AuroraBackground: View {
    var body: some View {
        ZStack {
            Color(hex: 0x05070D)
            RadialGradient(colors: [Color(hex: 0x1E8F5E).opacity(0.55), .clear],
                           center: UnitPoint(x: 0.25, y: 0.0), startRadius: 0, endRadius: 360)
            RadialGradient(colors: [Color(hex: 0x2A6FA8).opacity(0.45), .clear],
                           center: UnitPoint(x: 0.85, y: 0.05), startRadius: 0, endRadius: 320)
            RadialGradient(colors: [Color(hex: 0x4B2A7A).opacity(0.5), .clear],
                           center: UnitPoint(x: 0.5, y: 0.35), startRadius: 0, endRadius: 380)
        }
        .ignoresSafeArea()
    }
}

// Horizontal offsets of the zigzag, the same sequence as the web topic path.
enum PathLayout {
    static let offsets: [CGFloat] = [0, 56, 80, 40, -40, -72, -40]

    static func offset(for index: Int) -> CGFloat {
        offsets[index % offsets.count]
    }
}
