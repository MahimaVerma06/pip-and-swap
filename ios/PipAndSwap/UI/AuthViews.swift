import SwiftUI

struct WelcomeView: View {
    @EnvironmentObject var model: AppModel

    var body: some View {
        ScrollView {
            VStack(spacing: 12) {
                HStack(alignment: .bottom, spacing: 4) {
                    Mascot(color: G.momo, size: 64, ears: 1)
                    Mascot(color: G.pip, size: 110, ears: 2, hat: model.hat)
                    Mascot(color: G.giggi, size: 64, ears: 0)
                }
                .padding(.top, 40)
                Text("Pip & Swap")
                    .font(.system(size: 52, weight: .black))
                    .foregroundColor(G.accent)
                Text("The fast, friendly trading card game")
                    .foregroundColor(G.dim)
                    .padding(.bottom, 20)
                BigButton(title: "Sign in") { model.screen = .signIn }
                BigButton(title: "Create account", color: G.mint) { model.screen = .signUp }
                BigButton(title: "Play as guest", color: G.cardHi, textColor: .white) {
                    model.guest = true
                    model.screen = .home
                }
                BigButton(title: "🎈 Kids Zone", color: G.rose, textColor: .white) { model.screen = .kidsHome }
                    .padding(.top, 12)
                Text("Kids Zone needs no account and collects no data.")
                    .font(.system(size: 12))
                    .foregroundColor(G.dim)
                PrivacyLink()
            }
            .padding(24)
        }
    }
}

struct SignInView: View {
    @EnvironmentObject var model: AppModel
    @State private var email = ""
    @State private var password = ""
    @State private var error: String?

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 14) {
                BackButton { model.back() }
                Text("Welcome back")
                    .font(.system(size: 30, weight: .bold))
                    .foregroundColor(.white)
                GField(title: "Email", text: $email, keyboard: .emailAddress)
                GSecureField(title: "Password (8+ characters)", text: $password)
                if let error = error {
                    Text(error).foregroundColor(G.rose)
                }
                BigButton(title: "Sign in") {
                    error = model.signIn(email: email, password: password)
                }
                Text("Accounts in this version live only on this phone.")
                    .font(.system(size: 12))
                    .foregroundColor(G.dim)
                PrivacyLink()
            }
            .padding(24)
        }
    }
}

struct SignUpView: View {
    @EnvironmentObject var model: AppModel
    @State private var name = ""
    @State private var email = ""
    @State private var password = ""
    @State private var adult = false
    @State private var error: String?

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 14) {
                BackButton { model.back() }
                Text("Create your account")
                    .font(.system(size: 30, weight: .bold))
                    .foregroundColor(.white)
                GField(title: "Name", text: $name, keyboard: .default, capitalize: true)
                GField(title: "Email", text: $email, keyboard: .emailAddress)
                GSecureField(title: "Password (8+ characters)", text: $password)
                Toggle("I am 13 or older", isOn: $adult)
                    .foregroundColor(.white)
                    .tint(G.mint)
                if let error = error {
                    Text(error).foregroundColor(G.rose)
                }
                BigButton(title: "Create account", color: G.mint) {
                    if adult {
                        error = model.signUp(name: name, email: email, password: password)
                    } else {
                        error = "Accounts are for ages 13+. Younger players can use Kids Zone."
                    }
                }
                Text("Your account is saved only on this phone. Nothing is sent to a server.")
                    .font(.system(size: 12))
                    .foregroundColor(G.dim)
                PrivacyLink()
            }
            .padding(24)
        }
    }
}

struct GField: View {
    let title: String
    @Binding var text: String
    var keyboard: UIKeyboardType = .default
    var capitalize: Bool = false

    var body: some View {
        TextField("", text: $text, prompt: Text(title).foregroundColor(G.dim))
            .keyboardType(keyboard)
            .textInputAutocapitalization(capitalize ? .words : .never)
            .autocorrectionDisabled()
            .foregroundColor(.white)
            .padding(14)
            .background(G.card)
            .clipShape(RoundedRectangle(cornerRadius: 14))
    }
}

struct GSecureField: View {
    let title: String
    @Binding var text: String

    var body: some View {
        SecureField("", text: $text, prompt: Text(title).foregroundColor(G.dim))
            .foregroundColor(.white)
            .padding(14)
            .background(G.card)
            .clipShape(RoundedRectangle(cornerRadius: 14))
    }
}
