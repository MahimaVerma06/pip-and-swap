import SwiftUI

/// Pip & Swap's original characters, drawn in code (no image files).
/// ears: 0 = round (Giggi), 1 = long (Momo), 2 = pointy (Pip), 3 = antenna (Bubbles)
/// hat: "" (none), "party", "top" or "crown": prizes from the prize stall, worn by Pip
struct Mascot: View {
    let color: Color
    var size: CGFloat = 96
    var ears: Int = 0
    var bounce: Bool = true
    var hat: String = ""

    @State private var hop = false
    @State private var blink: CGFloat = 1

    var body: some View {
        Canvas { ctx, canvasSize in
            let w = canvasSize.width
            let ink = G.ink
            func circle(_ cx: CGFloat, _ cy: CGFloat, _ r: CGFloat) -> Path {
                Path(ellipseIn: CGRect(x: w * (cx - r), y: w * (cy - r), width: w * r * 2, height: w * r * 2))
            }
            switch ears {
            case 0:
                ctx.fill(circle(0.22, 0.24, 0.13), with: .color(color))
                ctx.fill(circle(0.78, 0.24, 0.13), with: .color(color))
            case 1:
                ctx.fill(Path(ellipseIn: CGRect(x: w * 0.24, y: 0, width: w * 0.16, height: w * 0.42)), with: .color(color))
                ctx.fill(Path(ellipseIn: CGRect(x: w * 0.60, y: 0, width: w * 0.16, height: w * 0.42)), with: .color(color))
            case 2:
                var left = Path()
                left.move(to: CGPoint(x: w * 0.16, y: w * 0.40))
                left.addLine(to: CGPoint(x: w * 0.24, y: w * 0.06))
                left.addLine(to: CGPoint(x: w * 0.44, y: w * 0.26))
                left.closeSubpath()
                var right = Path()
                right.move(to: CGPoint(x: w * 0.84, y: w * 0.40))
                right.addLine(to: CGPoint(x: w * 0.76, y: w * 0.06))
                right.addLine(to: CGPoint(x: w * 0.56, y: w * 0.26))
                right.closeSubpath()
                ctx.fill(left, with: .color(color))
                ctx.fill(right, with: .color(color))
            default:
                var stalk = Path()
                stalk.move(to: CGPoint(x: w * 0.5, y: w * 0.22))
                stalk.addLine(to: CGPoint(x: w * 0.5, y: w * 0.07))
                ctx.stroke(stalk, with: .color(ink), lineWidth: w * 0.03)
                ctx.fill(circle(0.5, 0.07, 0.07), with: .color(color))
            }
            // body + tummy
            ctx.fill(circle(0.5, 0.58, 0.40), with: .color(color))
            ctx.fill(
                Path(ellipseIn: CGRect(x: w * 0.30, y: w * 0.64, width: w * 0.40, height: w * 0.28)),
                with: .color(Color.white.opacity(0.35))
            )
            // eyes (blink squashes them)
            for cx in [CGFloat(0.36), CGFloat(0.64)] {
                let eh = w * 0.17 * blink
                ctx.fill(
                    Path(ellipseIn: CGRect(x: w * cx - w * 0.085, y: w * 0.50 - eh / 2, width: w * 0.17, height: eh)),
                    with: .color(.white)
                )
                if blink > 0.5 {
                    ctx.fill(circle(cx, 0.51, 0.045), with: .color(ink))
                }
            }
            // cheeks + smile
            let cheek = Color(hex: 0xFF8FA3).opacity(0.6)
            ctx.fill(circle(0.24, 0.63, 0.05), with: .color(cheek))
            ctx.fill(circle(0.76, 0.63, 0.05), with: .color(cheek))
            var smile = Path()
            smile.move(to: CGPoint(x: w * 0.41, y: w * 0.64))
            smile.addQuadCurve(to: CGPoint(x: w * 0.59, y: w * 0.64), control: CGPoint(x: w * 0.5, y: w * 0.73))
            ctx.stroke(smile, with: .color(ink), style: StrokeStyle(lineWidth: w * 0.03, lineCap: .round))
            let rose = Color(hex: 0xFF6B8B)
            let gold = Color(hex: 0xFFC53D)
            func rect(_ x: CGFloat, _ y: CGFloat, _ width: CGFloat, _ height: CGFloat) -> Path {
                Path(CGRect(x: w * x, y: w * y, width: w * width, height: w * height))
            }
            switch hat {
            case "party":
                var cone = Path()
                cone.move(to: CGPoint(x: w * 0.39, y: w * 0.23))
                cone.addLine(to: CGPoint(x: w * 0.50, y: w * 0.03))
                cone.addLine(to: CGPoint(x: w * 0.61, y: w * 0.23))
                cone.closeSubpath()
                ctx.fill(cone, with: .color(rose))
                var stripe = Path()
                stripe.move(to: CGPoint(x: w * 0.435, y: w * 0.15))
                stripe.addLine(to: CGPoint(x: w * 0.565, y: w * 0.15))
                ctx.stroke(stripe, with: .color(.white), lineWidth: w * 0.025)
                ctx.fill(circle(0.50, 0.035, 0.035), with: .color(gold))
            case "top":
                ctx.fill(rect(0.38, 0.01, 0.24, 0.19), with: .color(ink))
                ctx.fill(rect(0.38, 0.13, 0.24, 0.05), with: .color(rose))
                ctx.fill(rect(0.31, 0.19, 0.38, 0.05), with: .color(ink))
            case "crown":
                var crown = Path()
                crown.move(to: CGPoint(x: w * 0.35, y: w * 0.23))
                crown.addLine(to: CGPoint(x: w * 0.35, y: w * 0.05))
                crown.addLine(to: CGPoint(x: w * 0.43, y: w * 0.13))
                crown.addLine(to: CGPoint(x: w * 0.50, y: w * 0.02))
                crown.addLine(to: CGPoint(x: w * 0.57, y: w * 0.13))
                crown.addLine(to: CGPoint(x: w * 0.65, y: w * 0.05))
                crown.addLine(to: CGPoint(x: w * 0.65, y: w * 0.23))
                crown.closeSubpath()
                ctx.fill(crown, with: .color(gold))
                ctx.fill(circle(0.50, 0.16, 0.025), with: .color(rose))
            default:
                break
            }
        }
        .frame(width: size, height: size)
        .offset(y: bounce && hop ? -size * 0.08 : 0)
        .onAppear {
            withAnimation(.easeInOut(duration: 0.52 + Double(ears) * 0.06).repeatForever(autoreverses: true)) {
                hop = true
            }
        }
        .task {
            while !Task.isCancelled {
                try? await Task.sleep(nanoseconds: UInt64(2_900_000_000 + ears * 400_000_000))
                blink = 0.1
                try? await Task.sleep(nanoseconds: 150_000_000)
                blink = 1
            }
        }
    }
}

/// cast: 0 Giggi, 1 Momo, 2 Pip, 3 Bubbles
struct CastMascot: View {
    @EnvironmentObject var model: AppModel
    let who: Int
    var size: CGFloat = 96

    var body: some View {
        let colors = [G.giggi, G.momo, G.pip, G.bubbles]
        // Pip wears whatever hat the player has in use.
        Mascot(color: colors[min(max(who, 0), 3)], size: size, ears: who, hat: who == 2 ? model.hat : "")
    }
}
