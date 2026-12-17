# Booker – Firebase configuration

Booker runs entirely on the free **Spark** plan (no payment method). It uses only
Firebase Authentication and Cloud Firestore. It does **not** use Cloud Storage, which
requires the paid Blaze plan.

| File | Purpose |
| --- | --- |
| `firestore.rules` | Cloud Firestore security rules |
| `firebase.json` | Firebase CLI / emulator configuration |
| `firestore.indexes.json` | Composite indexes (none needed yet) |

## Publish the rules from the console (no tools needed)

Firebase console -> **Build -> Firestore Database -> Rules** -> paste `firestore.rules` -> **Publish**.

## Or publish with the Firebase CLI

```
npm install -g firebase-tools
firebase login
firebase use <your-project-id>
firebase deploy --only firestore:rules
```
Run the commands from this `firebase` folder.

## Rules at a glance

* `users/{uid}` and everything under it: readable and writable only by that user.
* The profile document is validated: fixed set of fields, size limits, `createdAt` and
  `userId` can't change, timestamps come from the server.
* The profile photo is a small Base64 JPEG in the optional `avatarBase64` field.
* `books/` and `categories/`: signed-in users can read; nobody can write from the app.

## Staying inside the free limits (Spark plan)

Cloud Firestore: 1 GiB stored, 50,000 reads/day, 20,000 writes/day, 20,000 deletes/day.
On Spark nothing is ever charged: if a limit is reached, requests simply fail until the
quota resets. Booker keeps an on-device cache, so most reads never leave the phone.
