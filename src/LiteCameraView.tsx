import { forwardRef, useImperativeHandle, useRef } from 'react';
import { Platform, PermissionsAndroid } from 'react-native';
import type { NativeSyntheticEvent } from 'react-native';
import NativeCameraView, {
  Commands,
  type CameraErrorEvent,
  type NativeProps,
  type PhotoCapturedEvent,
} from './LiteCameraViewNativeComponent';

export type LiteCameraViewProps = Omit<NativeProps, 'onPhotoCaptured'>;

export interface CameraViewRef {
  capture(): Promise<PhotoCapturedEvent>;
}

const CAPTURE_ERROR_CODES = new Set([
  'CAMERA_NOT_READY',
  'CAPTURE_IN_PROGRESS',
  'STORAGE_ERROR',
  'CAPTURE_FAILED',
]);

export const LiteCameraView = forwardRef<CameraViewRef, LiteCameraViewProps>(
  ({ onError, ...restProps }, ref) => {
    const nativeRef = useRef<never>(null);

    const pendingCapture = useRef<{
      resolve: (result: PhotoCapturedEvent) => void;
      reject: (error: Error) => void;
      promise: Promise<PhotoCapturedEvent> | undefined;
    } | null>(null);

    useImperativeHandle(
      ref,
      () => ({
        capture() {
          if (!pendingCapture.current) {
            if (!nativeRef.current)
              return Promise.reject(new Error('Camera view is not mounted.'));

            let thisResolve;
            let thisReject;

            const promise = new Promise<PhotoCapturedEvent>(
              (resolve, reject) => {
                thisResolve = resolve;
                thisReject = reject;
              }
            );

            if (thisResolve !== undefined && thisReject !== undefined) {
              pendingCapture.current = {
                resolve: thisResolve,
                reject: thisReject,
                promise,
              };
            }

            Commands.takePicture(nativeRef.current);
          }

          return pendingCapture.current?.promise as Promise<PhotoCapturedEvent>;
        },
      }),
      []
    );

    const handlePhotoCaptured = (
      event: NativeSyntheticEvent<PhotoCapturedEvent>
    ) => {
      const pending = pendingCapture.current;
      pendingCapture.current = null;
      pending?.resolve(event.nativeEvent);
    };

    const handleError = (event: NativeSyntheticEvent<CameraErrorEvent>) => {
      const { code, message } = event.nativeEvent;

      if (pendingCapture.current && CAPTURE_ERROR_CODES.has(code)) {
        const pending = pendingCapture.current;
        pendingCapture.current = null;
        const err = new Error(message);
        (err as Error & { code?: string }).code = code;
        pending.reject(err);
      }

      onError?.(event);
    };

    return (
      <NativeCameraView
        {...restProps}
        ref={nativeRef}
        onPhotoCaptured={handlePhotoCaptured}
        onError={handleError}
      />
    );
  }
);

LiteCameraView.displayName = 'LiteCameraView';

export const ensurePermission = async () => {
  if (Platform.OS === 'android') {
    const granted = await PermissionsAndroid.request(
      PermissionsAndroid.PERMISSIONS.CAMERA
    );

    return granted === PermissionsAndroid.RESULTS.GRANTED;
  }

  return true;
};
