import UIKit
import SwiftUI
import Shared

struct ComposeView: UIViewControllerRepresentable {
    func makeUIViewController(context: Self.Context) -> UIViewController {
        guard
            let environmentId = Bundle.main.object(forInfoDictionaryKey: "ENVIRONMENT") as? String,
            let apiBaseUrl = Bundle.main.object(forInfoDictionaryKey: "API_BASE_URL") as? String,
            !environmentId.isEmpty,
            !apiBaseUrl.isEmpty
        else {
            preconditionFailure("Missing iOS environment configuration")
        }
        return MainViewControllerKt.mainViewController(
            environmentId: environmentId,
            apiBaseUrl: apiBaseUrl
        )
    }

    func updateUIViewController(_ uiViewController: UIViewController, context: Self.Context) {}
}

struct ContentView: View {
    var body: some View {
        ComposeView()
            .ignoresSafeArea()
    }
}
