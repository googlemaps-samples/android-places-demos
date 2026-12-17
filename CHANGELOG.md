# Changelog

## [4.2.0](https://github.com/googlemaps-samples/android-places-demos/compare/v4.1.0...v4.2.0) (2026-12-17)


### Features

* **reviewer:** add :reviewer interactive QA and evaluation module ([#1116](https://github.com/googlemaps-samples/android-places-demos/issues/1116)) ([2bdbdb8](https://github.com/googlemaps-samples/android-places-demos/commit/2bdbdb8d35f97f2a96699e6e8f099778739e203d))

## [4.1.0](https://github.com/googlemaps-samples/android-places-demos/compare/v4.0.0...v4.1.0) (2026-12-16)


### Features

* **catalog:** add :common-ui unified 3-framework sample catalog module ([#1115](https://github.com/googlemaps-samples/android-places-demos/issues/1115)) ([074df98](https://github.com/googlemaps-samples/android-places-demos/commit/074df982bdc54a653bd4a121ac17b91662541880))
* **samples:** add 3-framework Text and Nearby Search samples with unit tests ([#1114](https://github.com/googlemaps-samples/android-places-demos/issues/1114)) ([8431f0d](https://github.com/googlemaps-samples/android-places-demos/commit/8431f0d93ad1c9c22bec552389a37a0efc570c35))
* upgrade to Places SDK for Android 6.0.2 and migrate removed legacy APIs ([#1092](https://github.com/googlemaps-samples/android-places-demos/issues/1092)) ([6a1cd28](https://github.com/googlemaps-samples/android-places-demos/commit/6a1cd2859e8c6a83019147e79149642a1c5981c4))

## [4.0.0](https://github.com/googlemaps-samples/android-places-demos/compare/v3.2.0...v4.0.0) (2026-10-02)


### ⚠ BREAKING CHANGES

* **deps:** update maps, places to latest versions and migrate kotlin-demos ([#1035](https://github.com/googlemaps-samples/android-places-demos/issues/1035))

### Features

* Add configurable Place Details demo ([#887](https://github.com/googlemaps-samples/android-places-demos/issues/887)) ([a1e2e43](https://github.com/googlemaps-samples/android-places-demos/commit/a1e2e434ebfc87499c451414af358ab3f2f2ef72))
* Add Full-Screen Widget Sample and Explanatory Comments ([#906](https://github.com/googlemaps-samples/android-places-demos/issues/906)) ([9ff9fe3](https://github.com/googlemaps-samples/android-places-demos/commit/9ff9fe34b8ef3581069a8f037abac1986878a9bc))
* add instrumented tests for MainActivity ([#875](https://github.com/googlemaps-samples/android-places-demos/issues/875)) ([558b434](https://github.com/googlemaps-samples/android-places-demos/commit/558b434ba916b439fa02821d41b9c88de9b19c50))
* Add Place Details Compose sample ([#908](https://github.com/googlemaps-samples/android-places-demos/issues/908)) ([9b8795e](https://github.com/googlemaps-samples/android-places-demos/commit/9b8795ea6d33e0b074e0ce3ddf5b18f262302d20))
* **demo-java:** implement edge-to-edge and update location bias ([#900](https://github.com/googlemaps-samples/android-places-demos/issues/900)) ([1111221](https://github.com/googlemaps-samples/android-places-demos/commit/1111221c3c94470ecc9aee38f26ecabc1fabcb6e))
* Improved Place Details Compose sample ([#964](https://github.com/googlemaps-samples/android-places-demos/issues/964)) ([f9fd021](https://github.com/googlemaps-samples/android-places-demos/commit/f9fd0213f62a9c2ce5529d33cfbd0f82f5189e05))
* Integrate AttributionId Flow ([#1076](https://github.com/googlemaps-samples/android-places-demos/issues/1076)) ([72500f8](https://github.com/googlemaps-samples/android-places-demos/commit/72500f8f21ddf23bd1b100dfc4058b07814b68c3))
* Overhaul snippets app into a multi-activity demo ([#955](https://github.com/googlemaps-samples/android-places-demos/issues/955)) ([14bc347](https://github.com/googlemaps-samples/android-places-demos/commit/14bc347b1cb762fb40b392f31078bb696c650fec))
* **PlaceDetailsCompose:** Enhance Place Details Compose sample ([#988](https://github.com/googlemaps-samples/android-places-demos/issues/988)) ([97da8ea](https://github.com/googlemaps-samples/android-places-demos/commit/97da8ea08cfbf34741f23c4eee78d57248418407))
* Places UI Kit 3D sample ([#907](https://github.com/googlemaps-samples/android-places-demos/issues/907)) ([6bc8f11](https://github.com/googlemaps-samples/android-places-demos/commit/6bc8f11e62807dbd4436282126841099f5caf389))
* Places UI kit sample ([#872](https://github.com/googlemaps-samples/android-places-demos/issues/872)) ([8d40d01](https://github.com/googlemaps-samples/android-places-demos/commit/8d40d01f232b3d4947309c496e5a80dadda8c20e))
* update android-places-demos to Places SDK 5.3.0 ([#1073](https://github.com/googlemaps-samples/android-places-demos/issues/1073)) ([4a53ae8](https://github.com/googlemaps-samples/android-places-demos/commit/4a53ae87ad9ddb2879892c6faf06c86c9ec432ba))
* update to places SDK 4.0.0 ([#746](https://github.com/googlemaps-samples/android-places-demos/issues/746)) ([00cefeb](https://github.com/googlemaps-samples/android-places-demos/commit/00cefeb17f8ab63bcdf1cb7241d8fae1986dcc1c))
* updated places 5.0.0 ([#960](https://github.com/googlemaps-samples/android-places-demos/issues/960)) ([32f2c9f](https://github.com/googlemaps-samples/android-places-demos/commit/32f2c9f16418ba8e675f00e04ae59e9f4c4f65cf))


### Bug Fixes

* add location permission check and implement configuration fade ([#1058](https://github.com/googlemaps-samples/android-places-demos/issues/1058)) ([d1754e6](https://github.com/googlemaps-samples/android-places-demos/commit/d1754e604e07d5272a258704c6559db620ce94b4))
* adds back missing region tag in build.gradle.kts file ([#819](https://github.com/googlemaps-samples/android-places-demos/issues/819)) ([7a99c94](https://github.com/googlemaps-samples/android-places-demos/commit/7a99c941d5e19741cdfbe70fb3d539e1a4fcb797))
* **ci:** require build-all instead of the removed test check ([#1085](https://github.com/googlemaps-samples/android-places-demos/issues/1085)) ([cc7cae1](https://github.com/googlemaps-samples/android-places-demos/commit/cc7cae1e6540e3b8b6bf1413b0dd2ba7d784f579))
* **demo-kotlin:** extract PlaceAutocomplete result status from result data ([#733](https://github.com/googlemaps-samples/android-places-demos/issues/733)) ([#1082](https://github.com/googlemaps-samples/android-places-demos/issues/1082)) ([794d84b](https://github.com/googlemaps-samples/android-places-demos/commit/794d84b507e2d4288c8e1f351272afe554e1360c))
* **deps:** update dependencies across android-places-demos ([#1071](https://github.com/googlemaps-samples/android-places-demos/issues/1071)) ([7f32ff3](https://github.com/googlemaps-samples/android-places-demos/commit/7f32ff3d05a7cea050857419a40c481deb1b3a06))
* exports activities so they can be launched directly ([#743](https://github.com/googlemaps-samples/android-places-demos/issues/743)) ([c9b6938](https://github.com/googlemaps-samples/android-places-demos/commit/c9b69382e5bed76a9c215f814aa77dabc78cc3a0))
* Improved place parser ([#778](https://github.com/googlemaps-samples/android-places-demos/issues/778)) ([379f25d](https://github.com/googlemaps-samples/android-places-demos/commit/379f25dc5d00ed38573cbddf3a25f259eee33680))
* Standardized Support and Terms of Service sections in README.md ([#975](https://github.com/googlemaps-samples/android-places-demos/issues/975)) ([6010f44](https://github.com/googlemaps-samples/android-places-demos/commit/6010f44b5a165da22a166e2e328fc9fa2e0f258e))
* Update demo app UI to support edge-to-edge ([#899](https://github.com/googlemaps-samples/android-places-demos/issues/899)) ([e551a2c](https://github.com/googlemaps-samples/android-places-demos/commit/e551a2c26d54cb75d4ffe055da74750cd9a701f7))
* update kotlin and resolve maps utils compilation crash ([#1060](https://github.com/googlemaps-samples/android-places-demos/issues/1060)) ([871c70b](https://github.com/googlemaps-samples/android-places-demos/commit/871c70b1b9f2a6048b1a66e3454a2aa095503fdc))
* updated upload-artifact version ([#745](https://github.com/googlemaps-samples/android-places-demos/issues/745)) ([22a6fb3](https://github.com/googlemaps-samples/android-places-demos/commit/22a6fb3f56d0b07f00f77b4f440d5446703b9459))


### Build System

* **deps:** update maps, places to latest versions and migrate kotlin-demos ([#1035](https://github.com/googlemaps-samples/android-places-demos/issues/1035)) ([d677b51](https://github.com/googlemaps-samples/android-places-demos/commit/d677b51e9282b89557f22f360ce5069193b5045a))
