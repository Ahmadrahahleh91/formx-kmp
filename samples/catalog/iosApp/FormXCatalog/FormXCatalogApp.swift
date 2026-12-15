import SwiftUI
import FormXCatalogShared

@main
struct FormXCatalogApp: App {
    var body: some Scene {
        WindowGroup {
            FormXCatalogContent()
                .ignoresSafeArea(.keyboard, edges: .bottom)
        }
    }
}

struct FormXCatalogContent: UIViewControllerRepresentable {
    func makeUIViewController(context: Context) -> UIViewController {
        CatalogBridgeKt.createFormXCatalogViewController()
    }

    func updateUIViewController(_ uiViewController: UIViewController, context: Context) {}
}
