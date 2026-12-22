# react-native-lite-camera

Lite weight camera to take videos and photos on react native apps.

Uses CameraX on android without any js dependency

iOS support is coming soon

## Installation


```sh
npm install react-native-lite-camera
```
or

```
yarn add react-native-lite-camera
```


## Usage


```js
import { useEffect, useRef, useState } from 'react';
import { LiteCameraView, ensurePermission } from "react-native-lite-camera";

// ...
const [granted, setGranted] = useState();

const cameraRef = useRef();

useEffect(() => {
  ensurePermission().then(setGranted);
}, []);

if (!granted) return null;

return (
  <View style={{ flex: 1 }}>
    <LiteCameraView
      ref={cameraRef}
      style={{ flex: 1 }}
      jpegQuality={70}
      flash="auto"
      facing="back"
      resizeMode={'contain'}
      active={true}
      onCameraReady={() => {
        console.log('onCameraReady called');
      }}
      onError={err => {
        console.error('cam onError:', err);
      }}
    />

    {/* snap a picture */}
    <Button
      title='Capture'
      onPress={async () => {
        const photo = await cameraRef.current.capture();
        // do something with the photo
      }} />
  </View>
);
```


## TODO

- ✅ Support Android
- 🛑 Support iOS
- ✅ Add feature for taking picture
- 🛑 Add feature for taking video

## Contributing

- [Development workflow](CONTRIBUTING.md#development-workflow)
- [Sending a pull request](CONTRIBUTING.md#sending-a-pull-request)
- [Code of conduct](CODE_OF_CONDUCT.md)

## License

MIT

---

Made with [create-react-native-library](https://github.com/callstack/react-native-builder-bob)
