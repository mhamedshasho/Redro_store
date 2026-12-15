# HTML Projects Marketplace

Place every standalone HTML project in its own folder under `htmls/`. The storefront scans these folders automatically; no edit to `catalog.json` is needed.

## Required structure

```text
htmls/
  project-folder/
    project.json
    index.html
    assets/
    project.zip
```

- `project.json` is required for the project to appear in the store.
- `index.html` (or the file named by `indexFile`) is the browser launch page.
- Include a `.zip` archive containing the complete project when users should be able to download its source/files.
- Keep all assets inside the project folder and use relative paths.
- Use unique folder names containing lowercase letters, numbers, and hyphens.

## project.json format

```json
{
  "name": "Example HTML Project",
  "description": "A short project description.",
  "version": "1.0.0",
  "indexFile": "index.html",
  "zipFile": "example-project.zip",
  "price": 5,
  "currency": "USD"
}
```

The `zipFile`, `price`, and `currency` fields are optional. If a price is listed, the store displays the fixed revenue split: 15% for Redro and 85% for the developer.

## Commercial terms

Publishing a paid project requires acceptance of Redro's fixed 15% share of each sale. This percentage is not negotiable or reducible. The developer's share is 85%. Payment methods and automated payment collection are not integrated in the store yet. Payment arrangements must be discussed through the official WhatsApp contact before a paid listing is activated.

## Important

GitHub Pages serves project files publicly. Do not upload secrets, private data, API keys, or files that should not be public. The store currently lists and opens HTML projects; it does not process payments or provide access control for paid downloads.

## Paid projects and file privacy

For a paid project, do **not** put its real `index.html`, source files, or ZIP archive in this public repository. Add only its public listing metadata (`project.json`) with `name`, `description`, `version`, and `price`; omit `indexFile` and `zipFile`. The store will show a WhatsApp purchase-request link instead of public open/download buttons. After payment is arranged and confirmed manually, deliver the project privately. Putting paid files in this public repository makes them publicly accessible and cannot be secured by hiding buttons in the storefront.
