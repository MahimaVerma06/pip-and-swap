import CommonCrypto
import Foundation

struct Profile {
    let name: String
    let email: String
    let games: Int
    let wins: Int
    let totalNet: Int
    let bestNet: Int
}

/// Play coins and prizes. One per account, plus one on the device for guests.
private struct Wallet: Codable {
    var coins = 0
    var owned: [String] = []
    var stall = "gold"
    var hat = ""
    /// One-off rewards already given, for example "practiceReward".
    var flags: [String] = []
}

private struct StoredUser: Codable {
    var name: String
    var salt: String
    var hash: String
    var games = 0
    var wins = 0
    var totalNet = 0
    var bestNet = 0
    var wallet: Wallet?
}

/// v1 account storage: everything stays on this device (UserDefaults).
/// Passwords are never stored, only a salted PBKDF2 hash.
/// To move to real cloud accounts later, replace this class with a Firebase Auth
/// + Firestore implementation that keeps the same public functions.
final class ProfileStore {
    private let defaults = UserDefaults.standard

    private func users() -> [String: StoredUser] {
        guard let data = defaults.data(forKey: "users"),
              let decoded = try? JSONDecoder().decode([String: StoredUser].self, from: data) else { return [:] }
        return decoded
    }

    private func save(_ users: [String: StoredUser]) {
        if let data = try? JSONEncoder().encode(users) {
            defaults.set(data, forKey: "users")
        }
    }

    func current() -> Profile? {
        guard let email = defaults.string(forKey: "session"), let u = users()[email] else { return nil }
        return Profile(name: u.name, email: email, games: u.games, wins: u.wins, totalNet: u.totalNet, bestNet: u.bestNet)
    }

    /// Returns nil on success, or a message to show the user.
    func signUp(name: String, email rawEmail: String, password: String) -> String? {
        let email = rawEmail.trimmingCharacters(in: .whitespacesAndNewlines).lowercased()
        let cleanName = name.trimmingCharacters(in: .whitespacesAndNewlines)
        if cleanName.count < 2 { return "Please enter your name" }
        if email.range(of: #"^[^@\s]+@[^@\s]+\.[^@\s]+$"#, options: .regularExpression) == nil {
            return "Please enter a valid email"
        }
        if password.count < 8 { return "Password needs at least 8 characters" }
        var all = users()
        if all[email] != nil { return "An account with this email already exists" }
        var salt = [UInt8](repeating: 0, count: 16)
        for i in 0..<salt.count { salt[i] = UInt8.random(in: 0...255) }
        all[email] = StoredUser(name: cleanName, salt: Data(salt).base64EncodedString(), hash: hash(password, salt: salt))
        save(all)
        defaults.set(email, forKey: "session")
        return nil
    }

    func signIn(email rawEmail: String, password: String) -> String? {
        let email = rawEmail.trimmingCharacters(in: .whitespacesAndNewlines).lowercased()
        guard let u = users()[email], let salt = Data(base64Encoded: u.salt) else {
            return "Email or password is incorrect"
        }
        if hash(password, salt: [UInt8](salt)) != u.hash { return "Email or password is incorrect" }
        defaults.set(email, forKey: "session")
        return nil
    }

    func signOut() {
        defaults.removeObject(forKey: "session")
    }

    /// App Store rule: an account created in the app must be deletable in the app.
    func deleteAccount() {
        guard let email = defaults.string(forKey: "session") else { return }
        var all = users()
        all[email] = nil
        save(all)
        signOut()
    }

    func recordGame(net: Int, won: Bool) {
        guard let email = defaults.string(forKey: "session") else { return }
        var all = users()
        guard var u = all[email] else { return }
        u.bestNet = u.games == 0 ? net : max(u.bestNet, net)
        u.games += 1
        u.wins += won ? 1 : 0
        u.totalNet += net
        all[email] = u
        save(all)
    }

    // Play coins and prizes belong to the signed-in account, or to this phone for guests.
    private func readWallet() -> Wallet {
        if let email = defaults.string(forKey: "session"), let u = users()[email] {
            return u.wallet ?? Wallet()
        }
        if let data = defaults.data(forKey: "guest"), let w = try? JSONDecoder().decode(Wallet.self, from: data) {
            return w
        }
        return Wallet()
    }

    private func writeWallet(_ wallet: Wallet) {
        if let email = defaults.string(forKey: "session") {
            var all = users()
            if var u = all[email] {
                u.wallet = wallet
                all[email] = u
                save(all)
                return
            }
        }
        if let data = try? JSONEncoder().encode(wallet) {
            defaults.set(data, forKey: "guest")
        }
    }

    func coins() -> Int { readWallet().coins }

    func addCoins(_ n: Int) {
        var w = readWallet()
        w.coins += n
        writeWallet(w)
    }

    func owned() -> [String] { readWallet().owned }

    func stall() -> String { readWallet().stall }

    func hat() -> String { readWallet().hat }

    /// Spend coins on a prize. Returns false when the balance is too low.
    func redeem(id: String, price: Int) -> Bool {
        var w = readWallet()
        if w.owned.contains(id) { return true }
        if w.coins < price { return false }
        w.coins -= price
        w.owned.append(id)
        writeWallet(w)
        return true
    }

    /// Put a hat on Pip or pick a stall colour. kind is "hat" or "stall".
    func use(kind: String, value: String) {
        var w = readWallet()
        if kind == "hat" { w.hat = value } else if kind == "stall" { w.stall = value }
        writeWallet(w)
    }

    /// True the first time it is called for a given one-off reward.
    func once(_ flag: String) -> Bool {
        var w = readWallet()
        if w.flags.contains(flag) { return false }
        w.flags.append(flag)
        writeWallet(w)
        return true
    }

    // Kids Zone keeps no personal data: just stars and stickers on this device.
    func kidsStars() -> Int {
        defaults.integer(forKey: "kidsStars")
    }

    func kidsStickers() -> [String] {
        defaults.stringArray(forKey: "kidsStickers") ?? []
    }

    func addKidsReward(stars: Int, sticker: String) {
        var list = kidsStickers()
        if !list.contains(sticker) { list.append(sticker) }
        defaults.set(kidsStars() + stars, forKey: "kidsStars")
        defaults.set(list, forKey: "kidsStickers")
    }

    private func hash(_ password: String, salt: [UInt8]) -> String {
        var out = [UInt8](repeating: 0, count: 32)
        let pw = Array(password.utf8).map { CChar(bitPattern: $0) }
        _ = CCKeyDerivationPBKDF(
            CCPBKDFAlgorithm(kCCPBKDF2), pw, pw.count, salt, salt.count,
            CCPseudoRandomAlgorithm(kCCPRFHmacAlgSHA256), 100_000, &out, out.count
        )
        return Data(out).base64EncodedString()
    }
}
