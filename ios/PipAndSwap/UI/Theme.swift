import SwiftUI

extension Color {
    init(hex: UInt32) {
        self.init(
            red: Double((hex >> 16) & 0xFF) / 255,
            green: Double((hex >> 8) & 0xFF) / 255,
            blue: Double(hex & 0xFF) / 255
        )
    }
}

struct Palette {
    let night: Color
    let card: Color
    let cardHi: Color
    let accent: Color
    let dim: Color
}

enum G {
    /// Stall colour in use. Change it through `AppModel.syncWallet()`, which also makes the
    /// screens redraw; setting it here alone does not.
    static var stall = "gold"

    static let defaultPalette = Palette(
        night: Color(hex: 0x12122B), card: Color(hex: 0x1F1F47), cardHi: Color(hex: 0x2C2C63),
        accent: Color(hex: 0xFFC53D), dim: Color(hex: 0xB6B6D8)
    )

    /// Stall colours. "gold" is the free default; the others are won at the prize stall.
    static let stalls: [String: Palette] = [
        "gold": defaultPalette,
        "ocean": Palette(
            night: Color(hex: 0x0D1B33), card: Color(hex: 0x16294D), cardHi: Color(hex: 0x203A6B),
            accent: Color(hex: 0x5CC8FF), dim: Color(hex: 0xB3C6E6)
        ),
        "sunset": Palette(
            night: Color(hex: 0x2A1226), card: Color(hex: 0x421B3C), cardHi: Color(hex: 0x5C2752),
            accent: Color(hex: 0xFF9F6B), dim: Color(hex: 0xE0BCD4)
        ),
        "forest": Palette(
            night: Color(hex: 0x0F2420), card: Color(hex: 0x183A33), cardHi: Color(hex: 0x235247),
            accent: Color(hex: 0x7BE495), dim: Color(hex: 0xB4D6CB)
        ),
    ]

    private static var palette: Palette { stalls[stall] ?? defaultPalette }

    static var night: Color { palette.night }
    static var card: Color { palette.card }
    static var cardHi: Color { palette.cardHi }
    static var accent: Color { palette.accent }
    static var dim: Color { palette.dim }
    static let mint = Color(hex: 0x4FE3B0)
    static let rose = Color(hex: 0xFF6B8B)

    // Kids Zone cast
    static let giggi = Color(hex: 0xFFD23F)
    static let momo = Color(hex: 0xFF8FB1)
    static let pip = Color(hex: 0x5CC8FF)
    static let bubbles = Color(hex: 0x7BE495)
    static let ink = Color(hex: 0x2B2B4A)
}

func suitColor(_ s: Suit) -> Color {
    switch s {
    case .ember: return Color(hex: 0xFF6B4A)
    case .sun: return Color(hex: 0xFFC53D)
    case .wave: return Color(hex: 0x4DA8FF)
    case .leaf: return Color(hex: 0x5BD68A)
    }
}

func signed(_ n: Int) -> String {
    n > 0 ? "+\(n)" : "\(n)"
}

struct BigButton: View {
    let title: String
    var color: Color = G.accent
    var textColor: Color = G.night
    var enabled: Bool = true
    /// Draws a white ring: the practice round uses it to show which button to press.
    var glow: Bool = false
    let action: () -> Void

    var body: some View {
        Button(action: action) {
            Text(title)
                .font(.system(size: 18, weight: .bold))
                .foregroundColor(textColor)
                .frame(maxWidth: .infinity, minHeight: 54)
                .background(color.opacity(enabled ? 1 : 0.4))
                .clipShape(RoundedRectangle(cornerRadius: 18))
                .overlay(
                    RoundedRectangle(cornerRadius: 18)
                        .strokeBorder(Color.white, lineWidth: glow ? 3 : 0)
                )
        }
        .disabled(!enabled)
    }
}

struct BackButton: View {
    var color: Color = G.dim
    let action: () -> Void

    var body: some View {
        HStack {
            Button(action: action) {
                Text("‹ Back").font(.system(size: 17, weight: .semibold)).foregroundColor(color)
            }
            Spacer()
        }
    }
}
