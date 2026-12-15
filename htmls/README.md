# HTML Projects Marketplace

Place every standalone HTML project in its own folder under `htmls/`. The storefront scans these folders automatically; no edit to `catalog.json` is needed.

## Required structure

```text
htmls/
  my-project/
    project.json
    index.html
    assets/
    css/
    js/
```

- `project.json` is required for the project to appear in the store.
- `index.html` (or the file named by `indexFile`) is the launch page.
- Keep all assets inside the project folder and use relative paths.
- The store can package the complete folder into a ZIP download automatically. You do not need to upload a ZIP.
- Use unique folder names containing lowercase letters, numbers, and hyphens.
- Folders beginning with `_` are treated as templates and are not listed.

## project.json format

```json
{
  "name": "Example HTML Project",
  "description": "A short project description.",
  "version": "1.0.0",
  "indexFile": "index.html",
  "price": 5,
  "currency": "USD"
}
```

The `price` and `currency` fields are optional. If a price is listed, the store displays the fixed revenue split: 15% for Redro and 85% for the developer.

## Commercial terms

Publishing a paid project requires acceptance of Redro's fixed 15% share of each sale. This percentage is not negotiable or reducible. The developer's share is 85%. Payment methods and automated payment collection are not integrated in the store yet. Payment arrangements must be discussed through the official WhatsApp contact before a paid listing is activated.

## Important

GitHub Pages serves project files publicly. Do not upload secrets, private data, API keys, or files that should not be public. The store currently lists, opens, and packages HTML projects; it does not process payments, restrict paid downloads, or verify purchases automatically.
