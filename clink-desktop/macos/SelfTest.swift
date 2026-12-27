import AppKit

func runSelfTest() throws {
    func check(_ condition: @autoclosure () -> Bool, _ message: String) throws {
        if !condition() {
            throw NSError(domain: "ClinkSelfTest", code: 1, userInfo: [NSLocalizedDescriptionKey: message])
        }
    }

    let pasteboard = NSPasteboard.withUniqueName()
    defer { pasteboard.releaseGlobally() }
    let clipboard = Clipboard(pasteboard: pasteboard)
    let app = ClinkApp(clipboard: clipboard)
    app.installMenu()
    app.setStatus("Ready")
    try check(pairingImage(link: "clink://pair?v=1") != nil, "The pairing window could not render a QR code")

    let original = clipboard.sequence
    let local = "Mac café 🙂\nsecond line"
    pasteboard.clearContents()
    try check(pasteboard.setString(local, forType: .string), "Could not seed a test pasteboard")
    try check(clipboard.readText(limit: 256) == Array(local.utf8), "Unicode text did not round trip")
    try check(clipboard.readText(limit: 4).isEmpty, "Oversized text was read")
    try check(clipboard.writeText("stale", expected: original) == .changed, "A remote write overwrote a new local copy")

    let remote = "Phone café 🙂"
    try check(clipboard.writeText(remote, expected: clipboard.sequence) == .written(clipboard.sequence),
              "Writing a remote copy returned the wrong change count")
    try check(pasteboard.string(forType: .string) == remote, "The remote copy could not be pasted")
    try check(clipboard.readText(limit: 256).isEmpty, "A remote copy would be sent back to the phone")

    let privateItem = NSPasteboardItem()
    try check(privateItem.setString("private fixture", forType: .string), "Could not set a private test item")
    try check(privateItem.setData(Data(), forType: Clipboard.concealed), "Could not set a privacy marker")
    pasteboard.clearContents()
    try check(pasteboard.writeObjects([privateItem]), "Could not seed a private test item")
    try check(clipboard.readText(limit: 256).isEmpty, "Concealed text would be sent to the phone")
}
