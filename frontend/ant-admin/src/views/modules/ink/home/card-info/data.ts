import expired from '../assets/expired.png';
import finished from '../assets/finished.png';
import offline from '../assets/offline.png';
import online from '../assets/online.png';
import updating from '../assets/updating.png';

export const queueData = [
  {
    title: 'Timeout',
    key: 'timeout',
    img: expired,
    color: '#ffbc4d',
  },
  {
    title: 'Updated',
    key: 'updated',
    img: updating,
    color: '#0183FF',
  },
  {
    title: 'Updating',
    key: 'updating',
    img: finished,
    color: '#44C477',
  },
];
export const tagData = [
  {
    title: 'Online',
    key: 'online',
    img: online,
    color: '#5473E8',
  },
  {
    title: 'Offline',
    key: 'offline',
    img: offline,
    color: '#5473E8',
  },
];
export const queueSeries = {
  xAxis: {
    type: 'category',
    data: ['Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat', 'Sun'],
  },
  yAxis: {
    type: 'value',
  },
  series: [
    {
      data: [150, 230, 224, 218, 135, 147, 260],
      type: 'line',
    },
  ],
};
