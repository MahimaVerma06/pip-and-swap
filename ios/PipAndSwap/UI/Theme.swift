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

enum G {
    static let night = Color(hex: 0x12122B)
    static let card = Color(hex: 0x1F1F47)
    static let cardHi = Color(hex: 0x2C2C63)
    static let accent = Color(hex: 0xFFC53D)
    static let mint = Color(hex: 0x4FE3B0)
    static let rose = Color(hex: 0xFF6B8B)
    static let dim = Color(hex: 0xB6B6D8)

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
    let action: () -> Void

    var body: some View {
        Button(action: action) {
            Text(title)
                .font(.system(size: 18, weight: .bold))
                .foregroundColor(textColor)
                .frame(maxWidth: .infinity, minHeight: 54)
                .background(color.opacity(enabled ? 1 : 0.4))
                .clipShape(RoundedRectangle(cornerRadius: 18))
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
